<div align="center">

# ADlyzis

An Active Directory threat detection console that turns Wazuh security events and the directory itself<br />
into identity risk, attack paths and investigation stories, in a glassmorphism desktop app.

<br />

![Java](https://img.shields.io/badge/Java-21-ED8B00?style=flat-square&logo=openjdk&logoColor=white)
![JavaFX](https://img.shields.io/badge/JavaFX-21-1565C0?style=flat-square)
![Maven](https://img.shields.io/badge/Maven-wrapper-C71A36?style=flat-square&logo=apachemaven&logoColor=white)
![Wazuh](https://img.shields.io/badge/Wazuh-SIEM-3595F9?style=flat-square)
![Active Directory](https://img.shields.io/badge/Active_Directory-lab.local-0078D4?style=flat-square&logo=windows&logoColor=white)

<sub>Group project · Cybersecurity · Active Directory security · 2025/2026</sub>

[Screenshots](#screenshots) &nbsp;·&nbsp; [Getting started](#getting-started) &nbsp;·&nbsp; [Data flow and build order](#data-flow-and-build-order) &nbsp;·&nbsp; [Project structure](#project-structure) &nbsp;·&nbsp; [Status](#status) &nbsp;·&nbsp; [Secrets](#secrets)

<br />

<img src="docs/screenshots/command-center.png" alt="ADlyzis command center" width="900" />

</div>

## Overview

ADlyzis watches a lab Active Directory domain (`lab.local`). Windows security events (logons, Kerberos tickets, group changes, Sysmon) come from **Wazuh**, and the objects and permissions of the domain come from **LDAP** on the domain controller. ADlyzis scores every identity, maps the paths an attacker could take to Domain Admins, correlates alerts into incidents and rebuilds them as attack stories.

This repository is the **JavaFX desktop frontend**: 31 screens in eight groups (Command, Discovery, Detection, Exposure, Investigation, Intelligence, Advanced Lab, Management). Every screen reads its data through service interfaces that currently return **mock data**, so the whole app runs without a lab. Connecting real data means replacing those mock services, in the order given below.

## Screenshots

<sub>Rendered from the app at 1440 × 900, on the built-in mock dataset.</sub>

<table>
  <tr>
    <td width="50%"><img src="docs/screenshots/sign-in.png" alt="Sign in" /><p align="center"><b>Sign in</b></p></td>
    <td width="50%"><img src="docs/screenshots/live-threat-monitor.png" alt="Live Threat Monitor" /><p align="center"><b>Live Threat Monitor · Wazuh event stream</b></p></td>
  </tr>
  <tr>
    <td><img src="docs/screenshots/ad-universe.png" alt="AD Universe" /><p align="center"><b>AD Universe · the whole domain as a graph</b></p></td>
    <td><img src="docs/screenshots/identity-explorer.png" alt="Identity Explorer" /><p align="center"><b>Identity Explorer · risk score and its reasons</b></p></td>
  </tr>
  <tr>
    <td><img src="docs/screenshots/attack-path-intelligence.png" alt="Attack Path Intelligence" /><p align="center"><b>Attack Path Intelligence · paths to Tier 0</b></p></td>
    <td><img src="docs/screenshots/blast-radius-simulator.png" alt="Blast Radius Simulator" /><p align="center"><b>Blast Radius Simulator</b></p></td>
  </tr>
  <tr>
    <td><img src="docs/screenshots/incidents.png" alt="Incidents" /><p align="center"><b>Incidents</b></p></td>
    <td><img src="docs/screenshots/attack-story-reconstruction.png" alt="Attack Story Reconstruction" /><p align="center"><b>Attack Story Reconstruction</b></p></td>
  </tr>
  <tr>
    <td><img src="docs/screenshots/detection-engine.png" alt="Detection Engine" /><p align="center"><b>Detection Engine · model vs Wazuh rules</b></p></td>
    <td><img src="docs/screenshots/detection-coverage.png" alt="Detection Coverage" /><p align="center"><b>Detection Coverage · MITRE techniques</b></p></td>
  </tr>
</table>

## Getting started

**Requirements**: a **JDK 21** (for example [Eclipse Temurin 21](https://adoptium.net/temurin/releases/?version=21)). Nothing else: the Maven wrapper downloads Maven and JavaFX on the first run.

```bash
git clone https://github.com/creepout777/ADlyzis.git
cd ADlyzis
mvnw.cmd javafx:run        # Windows
./mvnw javafx:run          # Linux / macOS
```

Sign in with **any** username and password (the sign-in is mocked), wait for the loading screen, and you land on the Command Center.

| Shortcut | Action |
|---|---|
| `Ctrl + K` | Search |
| `Alt + ←` | Back to the previous screen |
| `?` button (top bar) | Help and About |

Other commands:

```bash
mvnw.cmd compile           # build only
mvnw.cmd package           # build the jar into target/
```

In **IntelliJ IDEA**: *File → Open* → pick `pom.xml` → *Open as Project*, then in the Maven tool window run **Plugins → javafx → javafx:run**.

## Data flow and build order

Each screen depends on data that other screens produce, so **the backend has to be built level by level**. A screen can only show real data once everything above it in this diagram is connected.

```mermaid
flowchart TB
    subgraph SRC["Data sources"]
        LDAP[("LDAP<br/>DC01 · lab.local")]
        WAPI["Wazuh manager API<br/>agents and status"]
        WIDX[("Wazuh indexer<br/>4624 · 4625 · 4768 · 4769 · Sysmon")]
    end

    DB[("ADlyzis DB<br/>PostgreSQL or H2")]

    subgraph L0["Level 0 · build first, needs no other screen"]
        DS["Data Sources<br/>connector settings"]
        LIVE["Live Threat Monitor<br/>no DB"]
        SENS["Sensor Management<br/>no DB"]
        UNIV["AD Universe<br/>no DB"]
        REL["Relationship Explorer<br/>no DB"]
        DEV["Device Explorer<br/>no DB"]
        SET["Settings & RBAC"]
        SIM["Attack Simulation<br/>attack log"]
        TI["Threat Intelligence<br/>optional"]
        DEC["Identity Deception Lab<br/>optional"]
    end

    subgraph L1["Level 1 · needs level 0 data"]
        DET["Detection Engine<br/>model + Wazuh rules"]
        BEH["Behavior Analytics"]
        PATH["Attack Path Intelligence"]
        TEMP["Temporal Graph"]
        PRIV["Privilege Monitoring"]
        SURF["Attack Surface Explorer"]
    end

    subgraph L2["Level 2 · needs level 1 results"]
        CRED["Credential Threats"]
        IDN["Identity Explorer"]
        INC["Incidents"]
        BLAST["Blast Radius Simulator"]
        DRIFT["Privilege Drift Observatory"]
        MITRE["MITRE ATT&CK Explorer"]
        COV["Detection Coverage"]
    end

    subgraph L3["Level 3 · needs incidents"]
        TIME["Forensic Timeline"]
        STORY["Attack Story Reconstruction"]
        VAULT["Evidence Vault"]
    end

    subgraph L4["Level 4 · build last, combines everything"]
        CMD["Command Center"]
        REP["Reports"]
        AI["AI Investigation Assistant"]
    end

    DS -.->|configures| LDAP & WAPI & WIDX
    WIDX --> LIVE & TI & DEC
    WAPI --> SENS & DEV
    LDAP --> UNIV & REL & DEV & DEC
    LDAP -->|graph snapshots| DB
    SET -->|users, roles, audit| DB
    SIM -->|attack times = labels| DB
    TI -->|matches| DB
    DEC -->|decoys| DB

    WIDX -->|events| DET
    DB -->|labels| DET
    DET -->|features, model, detections| DB
    WIDX --> BEH
    BEH -->|baselines| DB
    DB -->|graph| PATH
    DB -->|snapshots| TEMP
    WIDX --> PRIV
    DB --> PRIV & SURF
    SIM -->|attack replay| SURF

    DET --> CRED & IDN & INC & MITRE & COV
    BEH --> IDN & INC
    PATH --> IDN & BLAST
    TEMP --> DRIFT
    SIM --> COV
    INC -->|incidents| DB

    INC --> TIME & STORY & VAULT
    WIDX --> TIME
    TIME --> STORY
    MITRE --> STORY
    VAULT -->|file hashes| DB

    DB --> CMD & REP & AI
    WIDX --> AI

    classDef src fill:#F3F4F6,stroke:#9CA3AF,color:#1F2440
    classDef db fill:#FEF3C7,stroke:#D97706,color:#1F2440
    classDef first fill:#E1F5EE,stroke:#0F9D6E,color:#1F2440
    classDef later fill:#EEEDFE,stroke:#7A5AF8,color:#1F2440
    class LDAP,WAPI,WIDX src
    class DB db
    class DS,LIVE,SENS,UNIV,REL,DEV,SET,SIM,TI,DEC first
    class DET,BEH,PATH,TEMP,PRIV,SURF,CRED,IDN,INC,BLAST,DRIFT,MITRE,COV,TIME,STORY,VAULT,CMD,REP,AI later
```

<sub>Dotted arrow = configuration only. "no DB" = reads Wazuh or LDAP live, no database needed. The PlantUML source is in <a href="docs/adlyzis-dataflow.puml">docs/adlyzis-dataflow.puml</a>.</sub>

### What to build first

Pick work from the **lowest level that is not finished**. The *Service* column is the interface in `ad.sentinel.service` whose mock you replace; the screens never talk to anything else.

| Level | Screen | Needs first | Data comes from | Service |
|:---:|---|---|---|---|
| **0** | Data Sources | nothing, **start here** | connector settings | `WazuhService` |
| 0 | Live Threat Monitor | Data Sources | Wazuh indexer, live | `WazuhService` |
| 0 | Sensor Management | Data Sources | Wazuh manager API, live | `WazuhService`, `AdGraphService` |
| 0 | AD Universe · Relationship Explorer · Device Explorer | Data Sources | LDAP on DC01, live | `AdGraphService` |
| 0 | Settings & RBAC | the database | users, roles, audit log | `SettingsService` |
| 0 | Attack Simulation | the database | attack log (the labels for the model) | `SimulationService` |
| 0 | Threat Intelligence · Identity Deception Lab | Data Sources | Wazuh, LDAP · *optional* | `IntelService` |
| **1** | Detection Engine | Wazuh events + Attack Simulation labels | model + Wazuh rules | `DetectionService` |
| 1 | Behavior Analytics | Wazuh events | per-identity baselines | `DetectionService` |
| 1 | Attack Path Intelligence · Temporal Graph | LDAP graph snapshots in the DB | graph analysis | `AttackPathService` |
| 1 | Privilege Monitoring | Wazuh events + graph | group changes (4728, 4732...) | `AttackPathService` |
| 1 | Attack Surface Explorer | graph + Attack Simulation | hardening checks | `AttackPathService` |
| **2** | Credential Threats · MITRE ATT&CK Explorer · Detection Coverage | Detection Engine | detections | `DetectionService` |
| 2 | Identity Explorer | Detection Engine, Behavior Analytics, Attack Paths | risk score per identity | `AdGraphService`, `DetectionService`, `AttackPathService` |
| 2 | Incidents | Detection Engine, Behavior Analytics | correlated detections | `IncidentService` |
| 2 | Blast Radius Simulator | Attack Path Intelligence | graph | `AttackPathService` |
| 2 | Privilege Drift Observatory | Temporal Graph | snapshots over time | `AttackPathService` |
| **3** | Forensic Timeline · Attack Story · Evidence Vault | Incidents | incidents + raw events | `IncidentService` |
| **4** | Command Center · Reports · AI Investigation Assistant | everything above | the whole database | several |

## Project structure

```
ADlyzis/
├── src/main/java/ad/sentinel/
│   ├── App.java                 # entry point: sign-in → loading → app shell
│   ├── model/                   # records: Identity, Host, Incident, Detection, AttackPath...
│   ├── service/                 # one interface per data domain + Services (the locator)
│   │   └── mock/                # mock implementations and the shared Lab dataset
│   └── ui/
│       ├── Theme.java, Motion.java
│       ├── components/          # glass cards, charts, graphs, tables, popovers, icons
│       ├── shell/               # sidebar, top bar, navigator, routes
│       └── screens/             # one package per sidebar group
├── src/main/resources/ad/sentinel/
│   ├── sentinel.css             # "Frost Light" design system
│   ├── fonts/                   # Inter, JetBrains Mono
│   └── icons/app/               # app icon in every size
├── mockups/                     # HTML design mockups, one per screen
├── assets/                      # logo and app icon (SVG)
├── docs/
│   ├── adlyzis-dataflow.puml    # data flow and build order
│   └── screenshots/
├── mvnw, mvnw.cmd, .mvn/        # Maven wrapper
└── pom.xml
```

To connect a real data source, implement the matching interface in `service/` (for example `WazuhService` against the Wazuh indexer API) and return it from `Services` instead of the mock.

## Status

- **Frontend complete, backend not started.** Every screen runs on mock data from `service/mock/Lab.java`, kept consistent across screens.
- The sign-in accepts any credentials. Real sign-in will be an LDAP bind against `lab.local`, with the role taken from the user's `ADlyzis-*` AD group.
- The lab environment (Wazuh, DC01, WS01) runs on AWS. Access details are shared privately with the group, not in this repository.

## Secrets

All passwords, keys and connection details (lab SSH key, Windows accounts, Wazuh, Active Directory, database) live in the team's **[Infisical](https://infisical.com)** project `ADlyzis`, environment `lab`. **Never commit a secret to this repository**: if you set up something with a password, add it to Infisical and tell the group.

| Infisical folder | Contains |
|---|---|
| `/aws` | lab SSH key, gateway IP |
| `/windows` | DC01 and WS01 administrator passwords |
| `/ad` | domain accounts, including the app's read-only account `adlyzis-ro` |
| `/wazuh` | dashboard, API and indexer accounts |
| `/db` | PostgreSQL connection and password |

---

<div align="center"><sub>Part of <a href="https://github.com/creepout777">Yassine Aitaouicha's projects</a></sub></div>
