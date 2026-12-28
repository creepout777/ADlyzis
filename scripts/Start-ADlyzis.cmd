@echo off
setlocal
pushd "%~dp0"
set "PSModulePath="
"%SystemRoot%\System32\WindowsPowerShell\v1.0\powershell.exe" -NoProfile -Command "$ErrorActionPreference='Stop'; if ([string]::IsNullOrWhiteSpace($env:ADLYZIS_WAZUH_TOKEN)) { $token=Read-Host 'Enter your ADlyzis feed token' -AsSecureString; if ($token.Length -eq 0) { Write-Error 'A feed token is required.' }; $env:ADLYZIS_WAZUH_TOKEN=[System.Net.NetworkCredential]::new('', $token).Password }; Start-Process -FilePath (Join-Path (Get-Location) 'ADlyzis.exe')"
if errorlevel 1 pause
popd
endlocal
