# Wazuh feed

How real events reach Live Threat Monitor, and how to run the feed.
For who can see what, see [access.md](access.md).

## How it works

The JavaFX client reads sanitized Windows Security event 4625 alerts through the
shared ADlyzis service. The service joins the Wazuh Manager inventory to Wazuh
Indexer results by agent ID. Wazuh keeps the raw alerts.

```mermaid
flowchart LR
    subgraph private["Private lab network"]
        Windows["Windows endpoints<br/>DCs and workstations"] --> Manager["Wazuh Manager"]
        Manager --> Indexer["Wazuh Indexer"]
        Manager -->|"Agent IDs and groups"| Feed["ADlyzis shared feed"]
        Indexer -->|"Indexed alerts"| Feed
    end
    Feed --> Proxy["Team HTTPS reverse proxy"]
    Proxy -->|"Sanitized alerts"| Desktop["ADlyzis JavaFX clients"]
```

## Add a device

1. Enroll its Wazuh agent, verify it is active, and assign it to a group
   such as `windows-dc` or `windows-workstations`.
2. Apply the corresponding Windows Security event collection and audit policy.
3. [Give people access](access.md#choose-which-machines-a-person-sees) to the group. The agent appears in the
   selector on the next inventory refresh, even when it has zero matching alerts.
   No application update is required for new agents in a permitted group.

## Configure the service

Run `scripts/serve-wazuh-alerts.py --access-file /path/to/access.json` centrally
with Python 3.11 or later. The service listens on loopback port 8766 by default.
It refreshes agent membership every 30 seconds and returns up to 50 alerts
for the selected scope.

| Environment variable | Purpose |
| --- | --- |
| `WAZUH_MANAGER_URL`, `WAZUH_MANAGER_CA` | HTTPS origin and trusted CA for Wazuh Manager |
| `WAZUH_MANAGER_USER`, `WAZUH_MANAGER_PASSWORD` | Service account with `agent:read` |
| `WAZUH_INDEXER_URL`, `WAZUH_INDEXER_CA` | HTTPS origin and trusted CA for Wazuh Indexer |
| `WAZUH_INDEXER_USER`, `WAZUH_INDEXER_PASSWORD` | Read-only service account scoped to alert indexes and the fields consumed by the feed |
| `WAZUH_ALERT_INDEX` | Optional index pattern. Default is `wazuh-alerts-4.x-*` |

The access file lists each person's token digest and groups. Its format and how to
change it are in [access.md](access.md).

For access-file mode, publish `GET /api/wazuh/alerts` through the team's HTTPS
reverse proxy. The [AD pilot](access.md#feed-server-pilot) also needs the
rate-limited sign-in and sign-out routes.
Forward the Authorization header to `127.0.0.1:8766`. Use a certificate trusted
by Java on the client PCs. Keep Manager and Indexer credentials on the server.
Verify group isolation after configuring access.

The lab can use `https://PUBLIC_IP:8443/api/wazuh/alerts`.
The [Nginx site configuration](deployment/adlyzis-ip.nginx.conf) reserves port 80
for ACME challenges and uses port 8443 for the feed. Replace
`ADLYZIS_PUBLIC_IP` with the server's public IPv4 address. Enable the port 80 server
first, obtain the IP-address certificate with Certbot's `shortlived` profile,
then enable the TLS server. Use `/var/lib/adlyzis-acme` as the ACME webroot and
reload Nginx on successful renewal. The AWS security group must permit ACME
validation on port 80 and allow authorized client networks to reach port 8443.

## Start the app with the live feed

Use JDK 21 or newer and run these commands from the repository root.
Replace the URL with the shared endpoint and enter your individual token.

```powershell
$secret = Read-Host 'ADlyzis feed token' -AsSecureString
$env:ADLYZIS_WAZUH_TOKEN = [System.Net.NetworkCredential]::new('', $secret).Password
$env:JDK_JAVA_OPTIONS = '-Dadlyzis.wazuh.url=https://HOSTNAME:8443/api/wazuh/alerts'
.\mvnw.cmd javafx:run
```

The username and password are not checked yet, so leave them blank and click
**Sign in**. Then look for **Live · Wazuh** and select a permitted group or agent.
The monitor labels an unavailable feed and dates a retained snapshot. A refused
request clears the alert rows.

## Troubleshooting

| The app shows | Check |
| --- | --- |
| Feed unavailable, "Check the Wazuh feed URL and access token" | The URL starts with `https://` and the token variable is set in the same PowerShell window |
| Access denied | The token is in the access file, and the service was restarted after the last change |
| Feed unavailable, "Waiting for the Wazuh feed" | Your public IP address is allowed on TCP 8443, and the service, Manager and Indexer are running |
| No matching alerts received | The feed works, there is no 4625 event for that machine |

## Lab validation

| Check | Result |
| --- | --- |
| Agent discovery | WS01 and DC01 visible as distinct agents |
| Real Indexer data | Nine WS01 alerts. Zero matching DC01 alerts at test time |
| Group and agent filters | WS01 and DC01 returned their own results |
| Permissions | An operator outside the group received no inventory and a direct agent request returned 403 |
| Authentication | Missing token returned 401 |
| Public HTTPS | The Java client reached the feed without SSH and verified both agents |
| TLS renewal | Certbot's renewal dry run succeeded |

Recorded on December 28, 2026. Repeat these checks after changing access.

## Local SSH collector (older demo)

Use the shared feed above unless it is unavailable.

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
