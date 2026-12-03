# Sentinel AD — JavaFX frontend

Desktop frontend only (Java 21 + JavaFX 21 + Maven). No backend: every screen
reads from mock services behind interfaces in `ad.sentinel.service`.

## Run

```
mvn javafx:run
```

`mvn package` builds the jar. Java 21 is required (JAVA_HOME must point at a
JDK 21); JavaFX itself comes from Maven, nothing else has to be installed.

If `mvn` is not on PATH, the Maven 3.9.9 distribution already cached on this
machine works directly:

```
"C:\Users\Creepout\.m2\wrapper\dists\apache-maven-3.9.9-bin\33b4b2b4\apache-maven-3.9.9\bin\mvn.cmd" javafx:run
```

## Flow

Sign in (any credentials are accepted) → loading screen → Command Center.
Alt+← steps back, ⌘K / Ctrl+K focuses the search field.

## Screens

31 routes: sign-in, loading and 29 screens in eight sidebar groups
(Command, Discovery, Detection, Exposure, Investigation, Intelligence,
Advanced Lab, Management). See `CLAUDE.md` for the full list and
`mockups/*.dc.html` for the design source of each one.

Built so far: theme and components, app shell, sign-in, loading,
Data Sources, Sensor Management. The remaining screens are still the
placeholder scaffold.

## Layout

```
src/main/java/ad/sentinel/
  App.java              Stage, scene, fonts, window icon, sign-in -> loading -> shell
  ui/Theme.java         palette + font loading
  ui/Motion.java        every animation, with the global Reduce motion switch
  ui/components/        GlassCard, FlexRow, Kpi, Chip, ScoreBar, Toggle, DataTable,
                        Charts, GraphView, TimelineView, SidePanel, Icons, Logo
  ui/shell/             FrostBackground, Sidebar, TopBar, Navigator, Route, Screen
  ui/screens/<group>/   one class per screen
  model/                records
  service/ + service/mock/   interfaces and the canonical lab dataset
src/main/resources/ad/sentinel/
  sentinel.css, fonts/
```
