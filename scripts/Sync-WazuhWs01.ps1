# Refresh a local snapshot of real WS01 failed sign-ins from Wazuh.
[CmdletBinding()]
param(
    [Parameter(Mandatory)] [string] $SshTarget,
    [Parameter(Mandatory)] [string] $KeyPath,
    [string] $FeedPath = (Join-Path ([IO.Path]::GetTempPath()) 'adlyzis-wazuh.tsv'),
    [string] $KnownHostsPath,
    [ValidateRange(5, 30)] [int] $IntervalSeconds = 18,
    [switch] $Once
)

$ErrorActionPreference = 'Stop'
$key = (Resolve-Path -LiteralPath $KeyPath).Path
$feed = [IO.Path]::GetFullPath($FeedPath)
$reader = Get-Content -LiteralPath (Join-Path $PSScriptRoot 'read-wazuh-ws01.py') -Raw
$encoded = [Convert]::ToBase64String([Text.Encoding]::UTF8.GetBytes($reader))
$remote = "printf %s '$encoded' | base64 -d | sudo -n python3 -"
$options = @('-o', 'BatchMode=yes', '-o', 'ConnectTimeout=8',
             '-o', 'StrictHostKeyChecking=yes', '-o', 'IdentitiesOnly=yes', '-i', $key)
if ($KnownHostsPath) {
    $knownHosts = (Resolve-Path -LiteralPath $KnownHostsPath).Path
    $options += @('-o', "UserKnownHostsFile=$knownHosts")
}

do {
    $lines = @(& ssh @options -- $SshTarget $remote)
    if ($LASTEXITCODE -ne 0 -or $lines.Count -eq 0) {
        if ($Once) { throw 'Wazuh snapshot refresh failed.' }
        Write-Warning 'Wazuh snapshot refresh failed. Retaining the last verified snapshot.'
    } else {
        $temporary = "$feed.$PID.tmp"
        try {
            [IO.File]::WriteAllLines($temporary, [string[]]$lines)
            Move-Item -LiteralPath $temporary -Destination $feed -Force
        } finally {
            if (Test-Path -LiteralPath $temporary) { Remove-Item -LiteralPath $temporary }
        }
        Write-Host "Wazuh snapshot refreshed. Matching alerts: $($lines.Count - 1)"
    }
    if (!$Once) { Start-Sleep -Seconds $IntervalSeconds }
} while (!$Once)
