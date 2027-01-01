package ad.sentinel.ui.screens.command;

import ad.sentinel.service.Services;
import ad.sentinel.service.WazuhAlertFeed;
import ad.sentinel.service.mock.Lab;
import ad.sentinel.ui.Theme;
import ad.sentinel.ui.components.Charts;
import ad.sentinel.ui.components.Chip;
import ad.sentinel.ui.components.DataTable;
import ad.sentinel.ui.components.FlexRow;
import ad.sentinel.ui.components.GlassCard;
import ad.sentinel.ui.components.Ui;
import ad.sentinel.ui.shell.Route;
import ad.sentinel.ui.shell.Screen;
import javafx.scene.Node;
import javafx.application.Platform;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.util.Duration;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.TreeSet;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.function.Supplier;

/** Live Threat Monitor, from {@code mockups/S-Live-Threat-Monitor.dc.html}. */
public class LiveThreatMonitorScreen extends Screen {

    private static final Color[] SPARK_COLORS = {Theme.PRIMARY, Theme.RED, Theme.VIOLET, Theme.GREEN};
    private static final double[][] SPARKS = {
            {3, 8, 14, 11, 23, 31, 37},
            {3, 3, 11.3, 3, 11.3, 22.7, 34},
            {3, 6.8, 6.8, 20.4, 13.6, 27.2, 34},
            {34, 22.7, 11.3, 5.7, 5.7, 3, 3}};

    private final DataTable stream = new DataTable(
            new String[]{"Time", "Level", "Event ID", "Description", "Account", "Host", ""},
            new double[]{0.11, 0.07, 0.09, 0.26, 0.19, 0.1, 0.12});
    private String filter = "All";
    private final boolean liveConfigured = WazuhAlertFeed.configured();
    private final boolean sharedConfigured = WazuhAlertFeed.sharedConfigured();
    private final ComboBox<FeedChoice> feedScope = new ComboBox<>();
    private static final FeedChoice ALL = new FeedChoice(WazuhAlertFeed.Scope.ALL, "All permitted machines");
    private WazuhAlertFeed.Snapshot snapshot;
    private boolean paused;
    private boolean refreshing;
    private WazuhAlertFeed feed;
    private final Supplier<WazuhAlertFeed> feedFactory;
    private final Runnable onSessionEnded;

    public LiveThreatMonitorScreen(Supplier<WazuhAlertFeed> feedFactory, Runnable onSessionEnded) {
        this.feedFactory = feedFactory;
        this.onSessionEnded = onSessionEnded;
    }

    private record FeedChoice(WazuhAlertFeed.Scope scope, String label) {
        @Override public String toString() { return label; }
    }

    @Override
    public Route route() {
        return Route.LIVE_THREAT_MONITOR;
    }

    @Override
    protected String pageTitle() {
        return "Live Threat Monitor";
    }

    @Override
    protected String pageSubtitle() {
        return liveConfigured ? "Windows failed sign-ins · real Wazuh alerts · timestamps in UTC."
                : "Demo data · sample Wazuh alerts.";
    }

    @Override
    protected Node[] actions() {
        if (liveConfigured) {
            Button pause = Ui.quiet("Pause stream");
            pause.setOnAction(e -> {
                paused = !paused;
                pause.setText(paused ? "Resume stream" : "Pause stream");
                if (paused) {
                    liveChipHolder.getChildren().setAll(Chip.badge("Paused", Chip.Tone.GREY));
                } else {
                    refreshFeed();
                }
            });
            if (sharedConfigured) {
                feedScope.setAccessibleText("Wazuh agent or group");
                feedScope.getItems().setAll(ALL);
                feedScope.setValue(ALL);
                feedScope.setOnAction(e -> {
                    if (feedScope.getValue() != null) {
                        snapshot = null;
                        fillStream();
                        if (!paused) {
                            liveChipHolder.getChildren().setAll(Chip.badge("Loading feed", Chip.Tone.GREY));
                            feedMessage.setText("Loading alerts for the selected machines.");
                        }
                        refreshFeed();
                    }
                });
                return onSessionEnded == null ? new Node[]{feedScope, pause} : new Node[]{feedScope};
            }
            return new Node[]{pause};
        }
        HBox tabs = new HBox(4);
        tabs.getStyleClass().add("segmented");
        String[] names = {"All", "4624", "4625", "4769", "Level ≥ 10"};
        List<Button> buttons = new ArrayList<>();
        for (String name : names) {
            Button tab = new Button(name);
            tab.getStyleClass().add("segment");
            if ("All".equals(name)) {
                tab.getStyleClass().add("segment-active");
            }
            tab.setOnAction(e -> {
                buttons.forEach(b -> b.getStyleClass().remove("segment-active"));
                tab.getStyleClass().add("segment-active");
                filter = name;
                fillStream();
            });
            buttons.add(tab);
            tabs.getChildren().add(tab);
        }

        Button pause = Ui.quiet("Pause stream");
        pause.setOnAction(e -> {
            boolean paused = pause.getText().startsWith("Pause");
            pause.setText(paused ? "Resume stream" : "Pause stream");
            setStreamLive(!paused);
        });
        return new Node[]{tabs, pause, Ui.action("Save view")};
    }

    @Override
    protected List<Node> rows() {
        if (liveConfigured) {
            refreshFeed();
            GlassCard card = GlassCard.titledWith("Wazuh event stream", "Windows Security · 4625",
                    liveChipHolder, feedMessage, stream);
            var refresh = new Timeline(new KeyFrame(Duration.seconds(sharedConfigured ? 8 : 3), e -> refreshFeed()));
            refresh.setCycleCount(Timeline.INDEFINITE);
            card.sceneProperty().addListener((observable, oldScene, newScene) -> {
                if (newScene == null) {
                    refresh.stop();
                } else {
                    refresh.play();
                }
            });
            return List.of(card);
        }
        return List.of(kpis(), row(streamCard(), rightColumn()));
    }

    private Node kpis() {
        FlexRow row = new FlexRow(18, 18);
        List<String[]> kpis = Services.wazuh().streamKpis();
        for (int i = 0; i < kpis.size(); i++) {
            String[] kpi = kpis.get(i);
            GlassCard card = sparkKpi(kpi[0], kpi[1], kpi[2], kpi[3], SPARK_COLORS[i], SPARKS[i],
                    i == 1 ? Theme.RED_DEEP : i == 3 ? Theme.GREEN_TEXT : null);
            row.add(card, 1, 188);
        }
        return row;
    }

    /** KPI tile with a sparkline, the shape this screen uses four times. */
    private GlassCard sparkKpi(String label, String value, String pill, String footer,
                             Color sparkColor, double[] spark, Color valueColor) {
        GlassCard card = new GlassCard(6);
        card.getStyleClass().remove("card-pad-lg");
        card.getStyleClass().add("kpi-pad");
        HBox head = pill == null || pill.isEmpty()
                ? Ui.row(8, Ui.lbl(label, "kpi-label"))
                : Ui.row(8, Ui.lbl(label, "kpi-label"), Ui.grow(),
                        "healthy".equals(pill) ? Chip.badge(pill, Chip.Tone.GREEN)
                                : Ui.pill(pill));
        var valueLabel = Ui.lbl(value, "kpi-value");
        if (valueColor != null) {
            valueLabel.setTextFill(valueColor);
        }
        double[] inverted = new double[spark.length];
        for (int i = 0; i < spark.length; i++) {
            inverted[i] = 40 - spark[i];
        }
        card.getChildren().addAll(head, valueLabel,
                Charts.sparkline(inverted, sparkColor, 120, 40), Ui.caption(footer));
        return card;
    }

    private final javafx.scene.layout.StackPane liveChipHolder = new javafx.scene.layout.StackPane();
    private final javafx.scene.control.Label feedMessage = Ui.caption("");

    private void refreshFeed() {
        if (paused || refreshing) {
            return;
        }
        try {
            if (feed == null) {
                feed = feedFactory.get();
            }
        } catch (IllegalArgumentException e) {
            liveChipHolder.getChildren().setAll(Chip.badge("Feed unavailable", Chip.Tone.GREY));
            feedMessage.setText("Check the Wazuh feed URL and access token.");
            return;
        }
        refreshing = true;
        var scope = selectedScope();
        CompletableFuture.supplyAsync(() -> {
            try {
                return feed.read(scope);
            } catch (IOException e) {
                throw new CompletionException(e);
            }
        }).whenComplete((next, error) -> Platform.runLater(() -> {
            refreshing = false;
            if (!paused) {
                if (!scope.equals(selectedScope())) {
                    refreshFeed();
                    return;
                }
                if (error != null && error.getCause() instanceof WazuhAlertFeed.AccessDenied denied) {
                    if (onSessionEnded != null && denied.sessionEnded()) {
                        onSessionEnded.run();
                        return;
                    }
                    snapshot = null;
                    updateScopes(List.of());
                    fillStream();
                    liveChipHolder.getChildren().setAll(Chip.badge("Access denied", Chip.Tone.GREY));
                    feedMessage.setText(onSessionEnded == null
                            ? "Check your feed token or select a permitted machine."
                            : "Select a machine permitted by your AD groups.");
                    return;
                }
                if (error != null && onSessionEnded != null) {
                    snapshot = null;
                    updateScopes(List.of());
                    fillStream();
                }
                updateFeed(error == null ? next : null);
            }
        }));
    }

    private WazuhAlertFeed.Scope selectedScope() {
        return feedScope.getValue() == null ? WazuhAlertFeed.Scope.ALL : feedScope.getValue().scope();
    }

    private void updateScopes(List<WazuhAlertFeed.Agent> agents) {
        var groups = new TreeSet<String>();
        agents.forEach(agent -> groups.addAll(agent.groups()));
        var choices = new ArrayList<FeedChoice>();
        choices.add(ALL);
        groups.forEach(group -> choices.add(new FeedChoice(
                new WazuhAlertFeed.Scope("group", group), "Group · " + group)));
        agents.forEach(agent -> choices.add(new FeedChoice(
                new WazuhAlertFeed.Scope("agent", agent.id()), agent.name() + " · " + agent.id())));
        if (!feedScope.getItems().equals(choices)) {
            var current = selectedScope();
            var listener = feedScope.getOnAction();
            feedScope.setOnAction(null);
            feedScope.getItems().setAll(choices);
            feedScope.setValue(choices.stream().filter(choice -> choice.scope().equals(current))
                    .findFirst().orElse(ALL));
            feedScope.setOnAction(listener);
        }
    }

    private void updateFeed(WazuhAlertFeed.Snapshot next) {
        if (next != null) {
            if (sharedConfigured) {
                updateScopes(next.agents());
            }
            if (snapshot == null || !snapshot.refreshed().equals(next.refreshed())) {
                snapshot = next;
                fillStream();
            }
        }
        if (next != null && next.recent()) {
            liveChipHolder.getChildren().setAll(Chip.badge("Live · Wazuh", Chip.Tone.GREEN));
            feedMessage.setText(snapshot.rows().isEmpty() ? "No matching alerts received." : "Account names are redacted.");
        } else {
            liveChipHolder.getChildren().setAll(Chip.badge("Feed unavailable", Chip.Tone.GREY));
            feedMessage.setText(snapshot == null ? "Waiting for the Wazuh feed."
                    : "Showing the last verified Wazuh snapshot from " + snapshot.refreshed() + ".");
        }
    }

    private GlassCard streamCard() {
        fillStream();
        setStreamLive(true);
        GlassCard card = GlassCard.titledWith("Event stream",
                "wazuh-alerts-* · Windows Security + Sysmon", liveChipHolder, stream);
        card.flex(2, 640);
        return card;
    }

    /** Swaps the Live chip for a paused one; the stream rows are mock data. */
    private void setStreamLive(boolean live) {
        liveChipHolder.getChildren().setAll(live
                ? Chip.badge("Demo", Chip.Tone.GREY)
                : Chip.badge("Paused", Chip.Tone.GREY));
    }

    private void fillStream() {
        stream.getChildren().removeIf(node -> node.getStyleClass().contains("data-table-row"));
        var rows = liveConfigured ? (snapshot == null ? List.<String[]>of() : snapshot.rows())
                : Services.wazuh().streamRows();
        for (String[] row : rows) {
            if (!matches(row)) {
                continue;
            }
            int level = Integer.parseInt(row[1].substring(1));
            Button triage = Ui.quiet("Triage");
            triage.setDisable(liveConfigured);
            triage.setTooltip(Ui.tip("Open " + row[2] + " at " + row[0] + " in the investigation view"));
            stream.row(
                    Ui.mono(row[0], "small"),
                    Chip.badge(row[1], level >= 10 ? Chip.Tone.RED : level >= 8 ? Chip.Tone.AMBER
                            : level >= 5 ? Chip.Tone.BLUE : Chip.Tone.GREY),
                    Ui.mono(row[2], "small"),
                    Ui.lbl(row[3], "small"),
                    Ui.row(8, Ui.initials(row[5], Ui.risk(level * 8), row[4]), Ui.lbl(row[4], "small", "t-blue")),
                    Ui.mono(row[6], "small"),
                    triage);
        }
    }

    private boolean matches(String[] row) {
        return switch (filter) {
            case "All" -> true;
            case "Level ≥ 10" -> Integer.parseInt(row[1].substring(1)) >= 10;
            default -> filter.equals(row[2]);
        };
    }

    private VBox rightColumn() {
        List<Charts.Bar> bars = new ArrayList<>();
        Color[] colors = {Theme.PRIMARY, Theme.VIOLET, Theme.RED, Theme.TEAL};
        List<String[]> volumes = Services.wazuh().eventsById();
        for (int i = 0; i < volumes.size(); i++) {
            bars.add(new Charts.Bar(volumes.get(i)[0], Double.parseDouble(volumes.get(i)[1]),
                    colors[i % colors.length]));
        }
        GlassCard byId = GlassCard.titled("Events by ID · today", null, Charts.hBars(bars, 150));

        GlassCard window = GlassCard.titled("Attack window", "from Kali · " + Lab.KALI_IP,
                Ui.wrapped("Password spray " + Lab.T_SPRAY.substring(0, 5)
                        + " · Kerberoasting " + Lab.T_KERBEROAST.substring(0, 5)
                        + " · AS-REP roasting " + Lab.T_ASREP.substring(0, 5), 320, "code-block"));

        VBox column = Ui.col(18, byId, window);
        FlexRow.setFlex(column, 1, 320);
        return column;
    }
}
