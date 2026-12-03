package ad.sentinel.ui.screens.command;

import ad.sentinel.model.Identity;
import ad.sentinel.service.Services;
import ad.sentinel.service.mock.Lab;
import ad.sentinel.ui.Theme;
import ad.sentinel.ui.components.Charts;
import ad.sentinel.ui.components.Chip;
import ad.sentinel.ui.components.DataTable;
import ad.sentinel.ui.components.FlexRow;
import ad.sentinel.ui.components.GlassCard;
import ad.sentinel.ui.components.GraphView;
import ad.sentinel.ui.components.ScoreBar;
import ad.sentinel.ui.components.Ui;
import ad.sentinel.ui.shell.Navigator;
import ad.sentinel.ui.shell.Route;
import ad.sentinel.ui.shell.Screen;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;

import java.util.List;

/** Command Center, from {@code mockups/Frost-Command.dc.html}. */
public class CommandCenterScreen extends Screen {

    private static final double[][] SPARKS = {
            {58, 60, 61, 64, 66, 69, 72},
            {1, 1, 2, 2, 3, 4, 5},
            {6, 6, 5, 5, 4, 4, 3},
            {0, 1, 1, 2, 1, 2, 2}};

    @Override
    public Route route() {
        return Route.COMMAND_CENTER;
    }

    @Override
    protected String pageTitle() {
        return "Command Center";
    }

    @Override
    protected String pageSubtitle() {
        return "The whole domain at a glance: identities, exposure and what needs attention now.";
    }

    @Override
    protected Node[] actions() {
        Button investigation = Ui.action("New investigation");
        investigation.setOnAction(e -> Navigator.open(Route.INCIDENTS));
        return new Node[]{investigation};
    }

    @Override
    protected List<Node> rows() {
        return List.of(kpis(), row(exposureCard(), rightColumn()),
                row(activityCard(), topIdentitiesCard()));
    }

    /* ------------------------------------------------------------- kpi ---- */

    private Node kpis() {
        FlexRow row = new FlexRow(18, 18);
        int[] distribution = Services.ad().riskDistribution();
        row.add(kpi("Identities", "+2", String.valueOf(Lab.IDENTITIES),
                "Users, services, computers", Theme.TEXT, Theme.PRIMARY, SPARKS[0]), 1, 188);
        row.add(kpi("High-risk identities", "+3 today", String.valueOf(Lab.HIGH_RISK),
                distribution[0] + " critical · " + distribution[1] + " high",
                Theme.RED_TEXT, Theme.RED, SPARKS[1]), 1, 188);
        row.add(kpi("Critical attack paths", "−2", String.valueOf(Lab.CRITICAL_PATHS),
                "Ending at Domain Admins", Theme.TEXT, Theme.AMBER_DEEP, SPARKS[2]), 1, 188);
        row.add(kpi("Active investigations", "1 high",
                String.valueOf(Services.incidents().openCount()),
                "Median age 6 h", Theme.TEXT, Theme.VIOLET, SPARKS[3]), 1, 188);
        return row;
    }

    /** The delta pill keeps its full text; the label beside it is what yields. */
    private static javafx.scene.control.Label pillOf(String text) {
        var l = Ui.lbl(text, "pill-counter");
        l.setMinWidth(javafx.scene.layout.Region.USE_PREF_SIZE);
        return l;
    }

    private GlassCard kpi(String label, String pill, String value, String footer,
                          Color valueColor, Color sparkColor, double[] spark) {
        GlassCard card = new GlassCard(6);
        card.getStyleClass().remove("card-pad-lg");
        card.getStyleClass().add("kpi-pad");
        var number = Ui.lbl(value, "kpi-value");
        number.setTextFill(valueColor);
        card.getChildren().addAll(
                Ui.row(8, Ui.lbl(label, "kpi-label"), Ui.grow(), pillOf(pill)),
                number,
                Charts.sparkline(spark, sparkColor, 120, 40),
                Ui.caption(footer));
        return card;
    }

    /* -------------------------------------------------------- exposure ---- */

    private GlassCard exposureCard() {
        GraphView graph = new GraphView(320);
        graph.node(new GraphView.GNode("john.doe", "john.doe", 0.1, 0.5, 10,
                Theme.RED, Color.WHITE, true, "risk 82 · 3 paths to Tier 0"));
        graph.node("ws03", "WS03", 0.33, 0.26, 8, Theme.PRIMARY);
        graph.node("dc01", "DC01", 0.6, 0.2, 9, Theme.RED_DEEP);
        graph.node("helpdesk", "HELPDESK", 0.36, 0.76, 8, Theme.VIOLET);
        graph.node("svc-backup", "svc-backup", 0.62, 0.8, 8, Theme.AMBER_DEEP);
        graph.node(new GraphView.GNode("da", "Domain Admins", 0.88, 0.52, 10,
                Theme.RED_DEEP, Color.WHITE, true, "Tier 0"));

        graph.edge("john.doe", "ws03", GraphView.EdgeKind.OBSERVED);
        graph.edge("ws03", "dc01", GraphView.EdgeKind.OBSERVED);
        graph.edge("john.doe", "helpdesk", GraphView.EdgeKind.OBSERVED);
        graph.edge("helpdesk", "svc-backup", GraphView.EdgeKind.THEORETICAL);
        graph.edge("svc-backup", "da", GraphView.EdgeKind.THEORETICAL);
        graph.edge("dc01", "da", GraphView.EdgeKind.THEORETICAL);

        Button simulate = Ui.ghost("Simulate blast radius →");
        simulate.setOnAction(e -> Navigator.open(Route.BLAST_RADIUS_SIMULATOR));

        HBox legend = Ui.row(14,
                Charts.legendDash(Theme.RED, "Observed", false),
                Charts.legendDash(Theme.AMBER_DEEP, "Theoretical", true));

        HBox footer = Ui.row(12,
                Ui.wrapped("Fix: remove HELPDESK GenericAll on svc-backup · "
                        + "closes the top critical path", 520, "banner"),
                Ui.grow(), simulate);

        GlassCard card = GlassCard.titledWith("Exposure graph · john.doe",
                "Shortest of " + Lab.CRITICAL_PATHS + " critical paths, from the riskiest identity",
                legend, graph, footer);
        card.flex(2, 600);
        return card;
    }

    /* ----------------------------------------------------------- right ---- */

    private VBox rightColumn() {
        VBox column = Ui.col(18, riskCard(), incidentCard());
        FlexRow.setFlex(column, 1, 320);
        return column;
    }

    private GlassCard riskCard() {
        int[] d = Services.ad().riskDistribution();
        var donut = Charts.donut(List.of(
                        new Charts.Slice("Critical", d[0], Theme.RED_DEEP),
                        new Charts.Slice("High", d[1], Theme.RED),
                        new Charts.Slice("Medium", d[2], Theme.AMBER_DEEP),
                        new Charts.Slice("Low", d[3], Theme.GREEN)),
                112, 12,
                Ui.col(0, Ui.lbl(String.valueOf(Lab.HIGH_RISK), "kpi-value"),
                        Ui.caption("high risk")));

        VBox legend = Ui.col(6, Ui.lbl("Identity risk", "card-title"),
                legendRow("Critical", d[0], Theme.RED_DEEP),
                legendRow("High", d[1], Theme.RED),
                legendRow("Medium", d[2], Theme.AMBER_DEEP),
                legendRow("Low", d[3], Theme.GREEN));

        GlassCard card = new GlassCard(14);
        card.getChildren().add(Ui.row(16, donut, legend));
        return card;
    }

    private HBox legendRow(String label, int count, Color color) {
        return Ui.row(8, Ui.dot(color, 4), Ui.lbl(label, "small", "t-muted"),
                Ui.grow(), Ui.lbl(String.valueOf(count), "small-bold"));
    }

    private GlassCard incidentCard() {
        var incident = Services.incidents().incident("INC-2026-0017");

        GlassCard card = new GlassCard(10);
        card.getChildren().add(Ui.row(8, Ui.mono(incident.id(), "small"), Ui.grow(),
                Chip.red(incident.severity().toUpperCase())));
        card.getChildren().add(Ui.lbl(incident.title(), "small-bold"));

        for (String[] step : Services.incidents().story(incident.id())) {
            card.getChildren().add(Ui.row(10, Ui.dot(Theme.RED, 4),
                    Ui.col(0, Ui.lbl(step[4], "small"),
                            Ui.caption(step[0] + " · " + step[2]))));
        }

        Button open = Ui.ghost("Open investigation →");
        open.setOnAction(e -> Navigator.open(Route.ATTACK_STORY_RECONSTRUCTION));
        card.getChildren().addAll(
                Ui.caption("Correlated signals · compromise not yet confirmed"), open);
        return card;
    }

    /* -------------------------------------------------------- activity ---- */

    private GlassCard activityCard() {
        GlassCard card = GlassCard.titled("Threat activity · 24h", "peak 08:00 · 14 events",
                Charts.area(Services.wazuh().eventsPerHour(), Theme.PRIMARY, 120),
                Charts.axis("00:00", "06:00", "08:41 INC-0017", "18:00", "23:00"));
        card.flex(2, 600);
        return card;
    }

    private GlassCard topIdentitiesCard() {
        DataTable table = new DataTable(new String[]{"Identity", "Main factor", "Score"},
                new double[]{0.34, 0.42, 0.24});

        List<Identity> top = Services.ad().identities().stream()
                .sorted((a, b) -> b.risk() - a.risk())
                .limit(5)
                .toList();
        for (Identity identity : top) {
            table.row(clicked -> Navigator.open(Route.IDENTITY_EXPLORER),
                    Ui.row(8, Ui.initials(identity.initials(), Ui.risk(identity.risk()), identity.name()),
                            Ui.col(0, Ui.lbl(identity.name(), "small", "t-blue"),
                                    Ui.caption(identity.kind()))),
                    Ui.lbl(identity.reason(), "small", "t-muted"),
                    ScoreBar.withValue(identity.risk(), 80, Ui.risk(identity.risk())));
        }

        Button viewAll = Ui.ghost("View all");
        viewAll.setOnAction(e -> Navigator.open(Route.IDENTITY_EXPLORER));

        GlassCard card = GlassCard.titledWith("Top threatened identities", null, viewAll, table);
        card.flex(1, 420);
        return card;
    }
}
