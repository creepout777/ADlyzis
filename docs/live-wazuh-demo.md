# Live Threat Monitor demo

[Issue #2](https://github.com/creepout777/ADlyzis/issues/2) set up Wazuh to collect Windows events. The live demo reads failed sign-ins from the Wazuh manager's alert logs over SSH. It shows only Windows event `4625` from agent `WS01`, with the UTC timestamp, Wazuh level, and rule ID. The snapshot omits account names, raw messages, and IP addresses.

Use the team's existing SSH access and verify the gateway host key through the private lab guide or the lab owner. The collector uses noninteractive sudo on the lab gateway to read Wazuh's alert logs. It makes no changes on the server.

From the repository root, run the collector in PowerShell. Replace the placeholder SSH target and key path with your own.

```powershell
.\scripts\Sync-WazuhWs01.ps1 -SshTarget 'ubuntu@YOUR_LAB_GATEWAY' -KeyPath 'C:\path\to\lab-key.pem'
```

In a second PowerShell window at the repository root, start the application with the same snapshot path.

```powershell
$feed = Join-Path ([IO.Path]::GetTempPath()) 'adlyzis-wazuh.tsv'
$env:JDK_JAVA_OPTIONS = '"-Dadlyzis.wazuh.alerts=' + $feed + '"'
.\mvnw.cmd javafx:run
```

After the app's demo sign-in, Live Threat Monitor opens automatically. Look for **Live · Wazuh** and a row with **4625** and **WS01**. When the collector stops refreshing, the monitor labels the last verified snapshot. Starting the app without the snapshot property keeps the demo dataset.

Verified on December 27, 2026 using the lab's Wazuh alert from WS01 at 15:28:42 UTC, rule 60122.
