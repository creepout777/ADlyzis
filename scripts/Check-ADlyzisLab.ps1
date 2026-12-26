<#
.SYNOPSIS
Checks the Active Directory baseline for ADlyzis issue #1.
.DESCRIPTION
Run locally on DC01 or WS01 in Windows PowerShell. The script reads domain
membership, sign-in audit policy, and recent sign-in event timestamps.
It does not change the machine or display credentials or event details.
#>
[CmdletBinding()]
param(
    [datetime] $Since = (Get-Date).AddHours(-1)
)

$computer = Get-CimInstance -ClassName Win32_ComputerSystem -ErrorAction Stop
if ($computer.Name -notin @('DC01', 'WS01')) {
    throw 'Run this check locally on the lab machine named DC01 or WS01.'
}

$isDomainController = $computer.DomainRole -in @(4, 5)
[pscustomobject]@{
    Computer = $computer.Name
    DomainOrWorkgroup = $computer.Domain
    JoinedToLabDomain = $computer.PartOfDomain -and $computer.Domain -eq 'lab.local'
    IsDomainController = $isDomainController
    ExpectedRole = if ($computer.Name -eq 'DC01') { 'Domain controller' } else { 'Domain member' }
} | Format-List

if ($computer.Name -eq 'WS01' -and $computer.PartOfDomain) {
    try {
        $secureChannel = Test-ComputerSecureChannel -ErrorAction Stop
        Write-Output "Domain secure channel healthy: $secureChannel"
    } catch {
        Write-Warning 'Could not verify the workstation secure channel. Use an elevated PowerShell session on WS01.'
    }
}

# Use the audit subcategory GUID so the query also works on non-English Windows.
$logonSubcategory = '{0CCE9215-69AE-11D9-BED3-505054503030}'
$audit = & auditpol.exe /get "/subcategory:$logonSubcategory" /r 2>&1
if ($LASTEXITCODE -eq 0) {
    Write-Output 'Effective sign-in audit policy'
    $audit | ConvertFrom-Csv | Format-List
} else {
    Write-Warning 'Could not read the sign-in audit policy. Use an elevated PowerShell session on the lab machine.'
}

foreach ($eventId in @(4624, 4625)) {
    try {
        $events = Get-WinEvent -FilterHashtable @{
            LogName = 'Security'
            Id = $eventId
            StartTime = $Since
        } -MaxEvents 3 -ErrorAction Stop

        Write-Output "Recent Security events for ID $eventId"
        $events | Select-Object Id, @{Name = 'TimeUtc'; Expression = { $_.TimeCreated.ToUniversalTime().ToString('o') } } |
            Format-Table -AutoSize
    } catch {
        if ($_.FullyQualifiedErrorId -like 'NoMatchingEventsFound*') {
            Write-Output "No Security events for ID $eventId since $($Since.ToString('o'))."
        } else {
            Write-Warning "Could not query Security event $eventId. Check that the session can read the Security log."
        }
    }
}
