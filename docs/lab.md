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

A failed sign-in (event 4625) is recorded
[on the machine where it was attempted](https://learn.microsoft.com/en-us/previous-versions/windows/it-pro/windows-10/security/threat-protection/auditing/event-4625).
A wrong password typed on WS01 shows under WS01.

## Real or demo

| Part of the app | Data |
| --- | --- |
| Live Threat Monitor, started with the feed | Real 4625 events from Wazuh |
| Live Threat Monitor, started without the feed | Demo |
| Every other screen, including the roles in Settings | Demo |
| Sign-in page | Demo, it accepts anything |

## More

- [Active Directory checks](issue-1-verification.md)
- [PostgreSQL access](postgresql-access.md)
