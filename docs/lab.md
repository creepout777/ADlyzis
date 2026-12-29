# Lab

What each machine does, and what in the app is real or demo.
Domain: `lab.local` (NetBIOS `LAB`), hosted on AWS.

## Machines

| Machine | Role | Monitored by Wazuh |
| --- | --- | :---: |
| DC01 | Domain controller. Holds the AD accounts and groups. | yes |
| WS01 | Windows workstation joined to the domain. | yes |
| Ubuntu gateway | Runs Wazuh and PostgreSQL. SSH entry point to the lab. | no |

The ADlyzis feed server also runs in the lab. It reads Wazuh and answers the
desktop app, see [wazuh-feed.md](wazuh-feed.md).

WS02, WS03 and KALI exist only in the app's demo data.

## Why the app shows both DC01 and WS01

The machine list in Live Threat Monitor shows **whose events you may see**, not
where you signed in. Access is given by Wazuh group, and the `default` group
contains both machines. To change it, see [access.md](access.md).

WS01 belongs to `default` and `view-ws01`. DC01 belongs to `default` and
`view-dc01`. Each viewer group contains only its named agent. Keep configuration
shared by both agents in `default`.

A failed sign-in (event 4625) is recorded
[on the machine where it was attempted](https://learn.microsoft.com/en-us/previous-versions/windows/it-pro/windows-10/security/threat-protection/auditing/event-4625).
A wrong password typed on WS01 shows under WS01.

## Real or demo

| Part of the app | Data |
| --- | --- |
| Live Threat Monitor, started with the feed | Real 4625 events from Wazuh |
| Live Threat Monitor, started without the feed | Demo |
| Every other screen, including the roles in Settings | Demo |
| Sign-in page | Demo in the deployed token mode. The AD pilot checks lab accounts over LDAPS. |

## Infrastructure checks for the AD pilot

- The feed server reaches DC01 on TCP 636. Its local hostname entry resolves
  `DC01.lab.local` to the address in the lab guide, and `ldap3` is installed.
  The pilot CA was exported from DC01's trusted store and matched to the chain
  of the LDAPS certificate the controller serves. The feed server verified the
  hostname and TLS chain with that CA. Both AD viewer groups exist and map to
  the Wazuh viewer groups above.
- The dedicated WS01 Indexer role can read `agent.id`, `targetUserName`,
  `ipAddress`, and `logonType`. The change kept its read permissions and
  document restriction. The ID-scoped verification returned nine WS01 4625
  alerts and zero DC01 alerts through that role. The query confirmed all three
  event fields were populated without printing their values.
- The isolated HTTPS pilot used separate temporary AD reader and WS01 viewer
  accounts. AD sign-in returned nine live WS01 alerts and a DC01 request returned
  HTTP 403. Sign-out revoked the session. Removing the viewer's AD group
  membership revoked a second session on the next membership refresh. Both
  temporary accounts were disabled afterward.
- Wazuh, Nginx, and the feed service were active and enabled. The Certbot renewal
  timer was active. These checks did not include a server reboot or a live
  certificate renewal.
- The gateway has a root-only backup under `/var/backups/adlyzis`. The Wazuh
  archive's `ossec.conf` was extracted and compared with the source. The
  PostgreSQL dump restored in an isolated Unix-socket instance, which was then
  stopped. The source database had no user tables, so this tested the restore
  procedure without validating application data. An off-host copy and full
  Wazuh recovery still need verification.

## More

- [Active Directory checks](issue-1-verification.md)
- [PostgreSQL access](postgresql-access.md)
