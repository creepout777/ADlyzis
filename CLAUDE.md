# Sentinel — JavaFX frontend (handoff brief)

## Goal
Build the **desktop frontend only** of Sentinel (Active Directory threat detection for a lab domain) in **Java 21 + JavaFX 21 + Maven**.
No backend, no Wazuh/LDAP calls yet: every screen reads from **mock services** behind interfaces, so a real backend can be plugged in later.

Why JavaFX and not Swing: JavaFX has CSS styling, `GaussianBlur`/`DropShadow` effects, `Timeline`/`Transition` animations and smooth vector shapes. The design below (frosted glass, gradients, animated paths) is not realistic in Swing.

## Reference material in this folder
- `mockups/*.dc.html` — the source of every screen (HTML/CSS). Open them as text to read exact layout, copy, colors, sizes. They are design-canvas files: `{{…}}`, `<sc-for>` and `<sc-if>` are template placeholders; the data they loop over is in the `<script>` at the bottom of each file.
- Live, clickable version of all screens: https://claude.ai/artifact/DsJiVGdviMGPDVo2vnbVjY (page "Frost Light").
- `assets/Sentinel-mark.svg`, `assets/Sentinel-logo.svg`, `assets/Sentinel-app-icon.svg` — the logo (Domain Block mark). Convert to JavaFX `SVGPath` (path data is inside the files).
- `docs/sentinel-dataflow.puml` — which menus depend on which (PlantUML, render at planttext.com).

## Lab context (use for all mock data)
- Domain `lab.local` on a private host-only network `192.168.100.0/24`, no Internet.
- Machines: `DC01` (Windows Server 2022, 192.168.100.10), `WS01`, `WS02`, `WS03` (clients .21–.23), `KALI` attacker (192.168.100.50, not monitored).
- Wazuh agent + Sysmon on every Windows machine. Events: 4624 (logon), 4625 (failed logon), 4769 (Kerberos service ticket), 4768 (Kerberos TGT, needed for AS-REP roasting).
- ~60 users created by script, service accounts `svc-sql` (Kerberoastable, RC4), `svc-web`, account `h.tazi` without Kerberos pre-auth. Key identities: `john.doe` (risk 82), `m.ouali` (unusual hour 02:13 on WS03).
- Attacks from Kali (S5–S6) with exact times: password spray 10:02:14, Kerberoasting 10:20:40, AS-REP roasting 10:35:05, unusual hour 02:13:08.
- Detection compares a **trained model** (Random Forest on per-account, per-hour features) with **custom Wazuh rules** (IDs 100100+).
- Hardening (S10–S12): long service-account passwords, pre-auth required, account lockout.
- Signed-in user shown in the sidebar: `SOC Analyst`, `LAB\soc.analyst · Tier 2`, default Windows-style grey avatar.
- Sign-in page: field "Work account" (`LAB\username or name@lab.local`), password with show/hide, "Trust this device for 8 h", Sign in, "Continue with company SSO", "Use a security key". Mock login accepts anything.

## Canonical mock dataset (single source of truth — use these numbers on every screen)
| Item | Value |
|---|---|
| Identities | 72 (60 users, 4 service accounts `svc-sql`, `svc-web`, `svc-backup`, `svc-deploy`, admins, computer accounts) |
| High-risk identities | 5 → critical: `john.doe` 82, `svc-sql` 77 · high: `m.ouali` 71, `helpdesk-03` 64, `svc-backup` 61 |
| Risk distribution | 2 critical · 3 high · 12 medium · 55 low |
| Machines | 4 domain machines (DC01, WS01, WS02, WS03) + KALI attacker |
| Wazuh agents | 4 / 4 active (IDs 001 DC01, 002 WS01, 003 WS02, 004 WS03), Sysmon on all 4 |
| Paths to Tier 0 | 5 listed, 3 critical: P-01 john.doe → HELPDESK → svc-backup → Domain Admins (observed), P-02 svc-sql → WS02 → DC01 (theoretical), P-03 m.ouali → WS03 → DC01 (observed) |
| Incidents | 2 open (INC-2026-0017 high · identity compromise john.doe; INC-2026-0015 medium · Kerberoasting on svc-sql), 3 contained/closed (0016 password spray from Kali, 0014 AS-REP roasting h.tazi, 0013 logon 02:13 m.ouali on WS03). Sidebar badge on Incidents = 2 |
| INC-2026-0017 story | 08:41 new source WS03 (4624, T1078) · 08:44 added to HELPDESK (4728, T1098) · 08:49 network logon to DC01 (4624 type 3, T1021) · 08:52 unusual Kerberos pattern (4769, T1550). "Compromise not yet confirmed." |
| Blast radius of john.doe | 13 objects: 6 users, 3 computers, 2 groups, 2 critical assets |
| Model vs rules | Model F1 0.91, rules F1 0.78; rules miss AS-REP (no 4768 yet) and unusual hour/machine; model misses AS-REP |
When a mockup and this table disagree, this table wins.

## Design system — "Frost Light"
Put all of this in one `sentinel.css` stylesheet with looked-up colors.

Colors
- Background gradient (125°): `#EAF1FF` → `#F1EEFF` → `#FCF1F7`, with three large soft blobs drifting slowly (`#BCD3FF`, `#E1D6FF`, `#FFD9E6`) and a faint 72 px grid (`rgba(70,90,170,.06)`).
- Text `#1F2440`, muted `#3A4163`, faint `#4A5175`.
- Primary blue `#1565C0`; red (risk / observed) `#D6264A`, text-red `#B01C3B`; amber (theoretical / warning) `#B45F06`, text-amber `#8E4A04`; green `#0E7C4E`; violet `#6B4FD8`; teal `#0E8A9A`; navy `#141A3A`.
- Borders `#E3E7F5`, tracks `#E6E9F5`, row lines `rgba(31,36,64,.08)`.
- Chip tones (text / bg / border): red `#B01C3B/#FDE8EC/#F7CBD4`, amber `#8E4A04/#FDF0DC/#F3D9AE`, green `#0B6B43/#E2F5EB/#BFE6D1`, blue `#1557B8/#E5EEFC/#C5D8F7`, violet `#5B3FC4/#EEE9FD/#D7CDF8`, grey `#4A5175/#EEF0F6/#DFE3EE`.

Glass card
- Fill `rgba(255,255,255,.58)`, 1 px border `rgba(255,255,255,.92)`, radius 20–24, soft shadow `rgba(60,80,160,.10)` blur 32 offset y 12, inner top highlight white.
- JavaFX has no backdrop blur. Recommended approach: draw the background (gradient + blobs + grid) once on a `Pane`; behind each glass card, place an `ImageView` showing a snapshot of the background region, clipped to the card's rounded rect, with `GaussianBlur(radius 18)`. Refresh the snapshot when the window resizes or when the blobs move (or pause the blobs while scrolling). If performance is poor, drop the blur and keep the semi-opaque white fill: it still reads as frosted.

Typography
- Plus Jakarta Sans (400/500/600/700/800) for UI, JetBrains Mono for IDs, times, event IDs, hashes. Bundle the TTF files in `src/main/resources/fonts` (both are OFL) and load them with `Font.loadFont`.
- Sizes: page title 26 / 800, card title 15 / 700, body 13, small 11–12, KPI value 28–30 / 700.

Logo
- Mark: hexagon (the AD domain) carved by two bars into an S, red dot `#FF4D6D`. Wordmark "Sentinel" (no "AD" badge).
- Shown only on: loading screen (white mark in a blue→violet `#2F5BEA → #7A5AF8` tile), top of the sign-in page's right panel, app/window icon. **Not** inside the dashboard.

Motion — put all of it in one `Motion` utility class, with a global "Reduce motion" switch (Settings) that makes every animation instant.
Ambient (always running, cheap):
- Background blobs: 3 circles drift with `TranslateTransition` + `ScaleTransition`, 22 s / 26 s / 30 s, `EASE_BOTH`, auto-reverse, infinite. Run them on the background layer only, so pages don't re-layout.
- "Live" dot: ring expands 0 → 9 px and fades out, 1.8 s loop. "Live" stream label blinks opacity 1 ↔ 0.35, 1.2 s.
- Key graph nodes (john.doe, Domain Admins): halo circle scales 0.92 ↔ 1.12 and fades 0.35 ↔ 0.9, 2.6–3.4 s.
- Observed attack paths: red dashed stroke (10, 4) with `strokeDashOffset` animated 0 → −56 in 1.6 s, linear, infinite. Theoretical paths: amber dashed (6, 8), 3.2 s. Removed edges: static green dashed.
- Primary button sheen: a light gradient bar slides across every 4.5 s.

On screen enter:
- Cards appear one after another: each fades 0 → 1 and rises 12 px → 0, 450 ms, ease-out, 50 ms stagger (max 0.7 s total delay).
- Line and area charts draw in: stroke dash length = path length, offset animates length → 0, 2–2.6 s, ease-out. Area fill fades in at the same time.
- Donuts sweep from 0 to their value, 1.4 s. KPI numbers count up from 0 in 800 ms.

Page switching (sidebar click, links, back/forward):
- The shell (sidebar, top bar, background) never moves; only the content area changes.
- Outgoing page: fade 1 → 0 and move up 8 px, 140 ms, ease-in. Then swap the node.
- Incoming page: fade 0 → 1 and rise 16 px → 0, 260 ms, ease-out, then its cards run their stagger.
- Sidebar: the white "active" pill slides vertically to the new item (`TranslateTransition`, 220 ms, ease-out) instead of jumping; the old item's text fades back to muted.
- Top bar: the breadcrumb/title cross-fades (120 ms out, 160 ms in).
- Ignore clicks while a transition runs; keep a back stack so Alt+← works.

Special transitions:
- Sign in → Loading: on "Sign in", the form card scales to 0.97 and fades out (220 ms) while the right panel slides 24 px right and fades. The loading screen fades in.
- Loading screen: the logo tile "breathes" (halo scale 1 ↔ 1.15, 2.8 s); the progress bar fills 0 → 100 % in 2.4 s while three status lines tick green one by one (Signed in · Connected to Wazuh · Loading AD graph). Then the whole screen fades out (300 ms) and the Command Center enters with the page-enter animation.
- Opening details (row click → side panel, e.g. selected device): panel slides in from the right 24 px + fades, 220 ms.
- Hover: cards lift 2 px and their shadow deepens (150 ms); buttons darken slightly and scale 0.98 on press; table rows get a light blue tint.

Performance: target 60 fps. Cache snapshots for the glass blur, set `setCache(true)` with `CacheHint.SPEED` on animated nodes, and pause ambient animations when the window is minimized.

Path color rule everywhere: **red solid/flowing = observed activity**, **amber dashed = theoretical (permission only)**.

## App shell (every screen except sign-in and loading)
- Left: glass sidebar (≈236 px). Top: account button (avatar, name, account, chevron). Then 8 groups with an icon, uppercase 10 px label, and items; active item = white pill with a blue dot. Badge "2" on Incidents.
- Top bar (glass): group/breadcrumb + screen title, search field with ⌘K hint, chips "Wazuh connected" (pinging dot), "LAB.LOCAL · DC01", "sync hh:mm:ss", notification bell with red dot.
- Content: page title + subtitle + actions row, then rows of glass cards that wrap.

Menus (file in `mockups/` → screen)
1. Command — Command Center `Frost-Command.dc.html`, Live Threat Monitor `S-Live-Threat-Monitor`
2. Discovery — AD Universe, Identity Explorer, Device Explorer, Relationship Explorer
3. Detection — Detection Engine, Behavior Analytics, Credential Threats, Privilege Monitoring
4. Exposure — Attack Path Intelligence, Blast Radius Simulator, Temporal Graph, Attack Surface Explorer
5. Investigation — Incidents, Attack Story Reconstruction, Forensic Timeline, Evidence Vault
6. Intelligence — AI Investigation Assistant, Threat Intelligence, MITRE ATT&CK Explorer, Detection Coverage
7. Advanced Lab — Attack Simulation, Identity Deception Lab, Privilege Drift Observatory
8. Management — Reports, Data Sources, Sensor Management, Settings & RBAC
Plus `Frost-Login.dc.html` (sign-in) and `Splash.dc.html` (loading). Flow: Sign in → Loading → Command Center.

## Architecture
```
src/main/java/ad/sentinel/
  App.java                      // Stage, scene, fonts, stylesheet, window icon
  ui/shell/                     // AppShell (sidebar + topbar + content), Navigator, Route enum (31 routes)
  ui/components/                // GlassCard, Kpi, Chip, ScoreBar, DataTable helpers, Sparkline, AreaChart,
                                // Donut, Heatmap, GraphView (nodes/edges/animated paths), Timeline/Swimlane, Toggle
  ui/screens/<group>/           // one class per screen, built from components
  model/                        // records: Identity, Host, Edge, WazuhEvent, Detection, Incident, AttackRun, ...
  service/                      // interfaces: WazuhService, AdGraphService, DetectionService, IncidentService, ...
  service/mock/                 // MockWazuhService etc. returning the lab data above
src/main/resources/ad/sentinel/
  sentinel.css, fonts/, icons/
```
- Use `module-info.java`, `javafx-maven-plugin` (`mvn javafx:run`).
- Charts: draw with `Canvas` or `Path`/`Polyline` (JavaFX built-in charts are hard to style to this look).
- Tables: `TableView` restyled in CSS, or simple `GridPane` rows for small tables.
- Icons: Ikonli with a line icon pack (e.g. Tabler or Feather), not emoji.

## Build order (from the data-flow diagram)
1. Shell, theme, components, sign-in, loading screen, navigation.
2. Level 0 screens (need no other screen): Data Sources, Sensor Management, Live Threat Monitor, AD Universe, Relationship Explorer, Device Explorer, Attack Simulation, Settings & RBAC.
3. Level 1: Detection Engine, Behavior Analytics, Attack Path Intelligence, Temporal Graph, Privilege Monitoring, Attack Surface Explorer.
4. Level 2: Credential Threats, Identity Explorer, Incidents, Blast Radius, Privilege Drift, MITRE ATT&CK Explorer, Detection Coverage.
5. Level 3: Forensic Timeline, Attack Story, Evidence Vault.
6. Level 4 (last): Command Center, Reports, AI Investigation Assistant.
Optional: Threat Intelligence, Identity Deception Lab.

## Definition of done (whole frontend)
- All 31 routes reachable from the sidebar or the sign-in flow; no placeholder screens left.
- Every screen matches its mockup (layout, copy, colors) using the canonical dataset.
- All motion above implemented, including page switching and the sign-in → loading → Command Center sequence, and the Reduce motion switch works.
- `mvn javafx:run` starts with no warnings; `mvn package` builds.
- A `README.md` with run instructions and a short screen list.

## Rules
- Frontend only. No network calls, no database; mock services only.
- Match the mockups' layout, copy and colors closely; English UI.
- Every screen must work at 1280–1920 px wide; cards wrap instead of overflowing.
- Accessible: real buttons, focus visible, text contrast ≥ 4.5:1, tooltips on icon-only buttons.
- Commit after each build step with a short message.
