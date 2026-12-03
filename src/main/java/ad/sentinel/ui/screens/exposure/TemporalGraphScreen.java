package ad.sentinel.ui.screens.exposure;

import ad.sentinel.service.Services;
import ad.sentinel.ui.Theme;
import ad.sentinel.ui.components.Charts;
import ad.sentinel.ui.components.Chip;
import ad.sentinel.ui.components.DataTable;
import ad.sentinel.ui.components.FlexRow;
import ad.sentinel.ui.components.GlassCard;
import ad.sentinel.ui.components.GraphView;
import ad.sentinel.ui.components.Kpi;
import ad.sentinel.ui.components.Ui;
import ad.sentinel.ui.shell.Route;
import ad.sentinel.ui.shell.Screen;
import javafx.scene.Node;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;

import java.util.List;

/** Temporal Graph, from {@code mockups/S-Temporal-Graph.dc.html}. */
public class TemporalGraphScreen extends Screen {

    private static final String[] DAYS = {"27", "28", "29", "30", "1", "2", "3"};

    @Override
    public Route route() {
        return Route.TEMPORAL_GRAPH;
    }

    @Override
    protected String pageTitle() {
        return "Temporal Graph";
    }

    @Override
    protected String pageSubtitle() {
        return "Compare two snapshots of the domain and see exactly which relationships changed.";
    }

    @Override
    protected Node[] actions() {
        return new Node[]{Ui.quiet("Play timeline"), Ui.action("Compare")};
    }

    @Override
    protected List<Node> rows() {
        return List.of(row(rangeCard()), row(diffCard(), rightColumn()));
    }

    private GlassCard rangeCard() {
        HBox range = Ui.row(28,
                field("From", "1 Dec 2026 · 06:00"),
                field("To", "3 Dec 2026 · 12:00"),
                Ui.grow(),
                snapshotStrip());
        GlassCard card = new GlassCard(0);
        card.getChildren().add(range);
        card.flex(1, 760);
        return card;
    }

    private VBox field(String label, String value) {
        return Ui.col(4, Ui.lbl(label, "field-label"), Ui.mono(value, "small"));
    }

    /** The seven daily snapshots, sized by how many Tier 0 paths each held. */
    private VBox snapshotStrip() {
        List<String[]> snapshots = Services.paths().snapshots();
        HBox bars = new HBox(6);
        HBox labels = new HBox(6);
        for (int i = 0; i < DAYS.length; i++) {
            int paths = Integer.parseInt(snapshots.get(i)[3]);
            var block = Ui.colorBlock(i == DAYS.length - 1 ? Theme.PRIMARY : Theme.BORDER_2,
                    22, 8 + paths * 4.0, 4);
            javafx.scene.control.Tooltip.install(block,
                    Ui.tip(snapshots.get(i)[0] + " · " + paths + " paths to Tier 0"));
            bars.getChildren().add(block);

            var label = Ui.mono(DAYS[i], "tiny", "t-faint");
            label.setMinWidth(22);
            label.setPrefWidth(22);
            label.setAlignment(javafx.geometry.Pos.CENTER);
            labels.getChildren().add(label);
        }
        bars.setAlignment(javafx.geometry.Pos.BOTTOM_LEFT);
        return Ui.col(6, Ui.lbl("Daily snapshots", "tiny", "t-faint"), bars, labels);
    }

    private GlassCard diffCard() {
        GraphView graph = new GraphView(260);
        graph.node(new GraphView.GNode("john.doe", "john.doe", 0.14, 0.6, 9,
                Theme.RED, Color.WHITE, true, "added to HELPDESK at 08:44"));
        graph.node("helpdesk", "HELPDESK", 0.36, 0.84, 7, Theme.VIOLET);
        graph.node("svc-backup", "svc-backup", 0.59, 0.6, 7, Theme.AMBER_DEEP);
        graph.node(new GraphView.GNode("da", "Domain Admins", 0.84, 0.56, 9,
                Theme.RED_DEEP, Color.WHITE, true, "Tier 0"));
        graph.node("ea", "Enterprise Admins", 0.84, 0.86, 7, Theme.GREY_MID);

        graph.edge("john.doe", "helpdesk", GraphView.EdgeKind.OBSERVED);
        graph.edge("helpdesk", "svc-backup", GraphView.EdgeKind.OBSERVED);
        graph.edge("svc-backup", "da", GraphView.EdgeKind.OBSERVED);
        graph.edge("john.doe", "ea", GraphView.EdgeKind.REMOVED);

        GlassCard card = GlassCard.titled("What changed on the path to Tier 0",
                "red = added · dashed green = removed", graph,
                Ui.row(16, Charts.legendDash(Theme.RED, "added", false),
                        Charts.legendDash(Theme.GREEN, "removed", true)));
        card.flex(2, 560);
        return card;
    }

    private VBox rightColumn() {
        int[] totals = Services.paths().changeTotals();
        FlexRow kpis = new FlexRow(14, 14);
        kpis.add(Kpi.text("Edges added", null, "+" + totals[0], null, Theme.RED_TEXT), 1, 120);
        kpis.add(Kpi.text("Edges removed", null, "−" + totals[1], null, Theme.GREEN_TEXT), 1, 120);
        kpis.add(Kpi.text("New paths to Tier 0", null, "+" + totals[2], null, Theme.RED_TEXT), 1, 140);

        DataTable table = new DataTable(
                new String[]{"", "Object", "Change", "Target", "When", "Impact"},
                new double[]{0.05, 0.2, 0.18, 0.2, 0.18, 0.19});
        for (String[] change : Services.paths().changeList()) {
            boolean added = "+".equals(change[0]);
            table.row(
                    Ui.lbl(change[0], "small-bold", added ? "t-red" : "t-green"),
                    Ui.bold(change[1]),
                    Ui.lbl(change[2], "small", "t-muted"),
                    Ui.lbl(change[3], "small"),
                    Ui.mono(change[4], "small", "t-faint"),
                    added ? Chip.red("adds exposure") : Chip.green("reduces exposure"));
        }
        GlassCard changes = GlassCard.titled("Change list",
                Services.paths().changeList().size() + " changes affecting Tier 0", table);

        VBox column = Ui.col(18, kpis, changes);
        FlexRow.setFlex(column, 2, 520);
        return column;
    }
}
