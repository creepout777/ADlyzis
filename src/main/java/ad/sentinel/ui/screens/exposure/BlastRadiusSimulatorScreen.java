package ad.sentinel.ui.screens.exposure;

import ad.sentinel.service.Services;
import ad.sentinel.service.mock.Lab;
import ad.sentinel.ui.Theme;
import ad.sentinel.ui.components.Charts;
import ad.sentinel.ui.components.Chip;
import ad.sentinel.ui.components.DataTable;
import ad.sentinel.ui.components.FlexRow;
import ad.sentinel.ui.components.GlassCard;
import ad.sentinel.ui.components.GraphView;
import ad.sentinel.ui.components.Ui;
import ad.sentinel.ui.shell.Route;
import ad.sentinel.ui.shell.Screen;
import javafx.scene.Node;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;

import java.util.ArrayList;
import java.util.List;

/**
 * Blast Radius Simulator, from {@code mockups/S-Blast-Radius-Simulator.dc.html}.
 * The three rings are direct, theoretical and observed reach from one identity.
 */
public class BlastRadiusSimulatorScreen extends Screen {

    private static final String IDENTITY = "john.doe";

    @Override
    public Route route() {
        return Route.BLAST_RADIUS_SIMULATOR;
    }

    @Override
    protected String pageTitle() {
        return "Blast Radius Simulator";
    }

    @Override
    protected String pageSubtitle() {
        return "Hypothetical scenario: what an attacker could reach from one compromised identity.";
    }

    @Override
    protected Node[] actions() {
        return new Node[]{Ui.quiet("Change identity"), Ui.action("Run simulation")};
    }

    @Override
    protected List<Node> rows() {
        List<Node> rows = new ArrayList<>();
        rows.add(Ui.wrapped("Simulation only · nothing is changed in Active Directory. "
                + "Results come from the permission graph of 3 Dec 06:00 and Wazuh sessions.",
                1200, "banner"));
        rows.add(row(radiusCard(), rightColumn()));
        return rows;
    }

    /* ----------------------------------------------------------- rings ---- */

    private GlassCard radiusCard() {
        GraphView graph = new GraphView(420);
        graph.node(new GraphView.GNode(IDENTITY, IDENTITY, 0.5, 0.5, 11,
                Theme.RED, Color.WHITE, true, "compromised identity"));

        List<String[]> objects = Services.paths().blastRadius(IDENTITY);
        double[] radii = {0.15, 0.28, 0.4};
        int index = 0;
        for (String[] object : objects) {
            int ring = switch (object[0]) {
                case "Group" -> 0;
                case "Computer" -> 1;
                default -> 2;
            };
            double angle = index * 2 * Math.PI / objects.size();
            double x = 0.5 + Math.cos(angle) * radii[ring];
            double y = 0.5 + Math.sin(angle) * radii[ring] * 1.08;
            Color fill = switch (ring) {
                case 0 -> Theme.RED;
                case 1 -> Theme.AMBER_DEEP;
                default -> Theme.PRIMARY;
            };
            String id = "o" + index;
            graph.node(new GraphView.GNode(id, object[1], x, y, 6, fill, Color.WHITE, false,
                    object[0] + " · " + object[2]));
            graph.edge(IDENTITY, id, ring == 0 ? GraphView.EdgeKind.OBSERVED
                    : GraphView.EdgeKind.THEORETICAL);
            index++;
        }

        HBox legend = Ui.row(16,
                Charts.legend(Theme.RED, "direct"),
                Charts.legend(Theme.AMBER_DEEP, "theoretical"),
                Charts.legend(Theme.PRIMARY, "observed"));

        GlassCard card = GlassCard.titledWith("What if " + IDENTITY + " is compromised?",
                Lab.BLAST_RADIUS_OBJECTS + " potentially affected objects", legend, graph);
        card.flex(2, 560);
        return card;
    }

    /* ---------------------------------------------------------- impact ---- */

    private VBox rightColumn() {
        VBox column = Ui.col(18, impactCard(), reachableCard());
        FlexRow.setFlex(column, 1, 380);
        return column;
    }

    private GlassCard impactCard() {
        int[] breakdown = Services.paths().blastRadiusBreakdown(IDENTITY);
        String[] labels = {"Users", "Computers", "Groups", "Critical assets"};
        FlexRow tiles = new FlexRow(14, 14);
        for (int i = 0; i < labels.length; i++) {
            var value = Ui.lbl(String.valueOf(breakdown[i]), "kpi-value");
            if (i == 3) {
                value.setTextFill(Theme.RED_TEXT);
            }
            VBox tile = Ui.col(2, value, Ui.caption(labels[i]));
            tiles.add(tile, 1, 110);
        }
        return GlassCard.titled("Impact", null, tiles);
    }

    private GlassCard reachableCard() {
        DataTable table = new DataTable(new String[]{"Object", "Class", "Access", "Via"},
                new double[]{0.28, 0.2, 0.22, 0.3});
        table.row(Ui.lbl("DC01", "small"), Chip.red("Critical"), Chip.red("observed"),
                Ui.mono("WS03 → AdminTo", "small", "t-faint"));
        table.row(Ui.lbl("Domain Admins", "small"), Chip.red("Critical"),
                Chip.amber("theoretical"), Ui.mono("3 hops", "small", "t-faint"));
        table.row(Ui.lbl("WS01", "small"), Chip.amber("Tier 1"), Chip.red("direct"),
                Ui.mono("HasSession", "small", "t-faint"));
        table.row(Ui.lbl("HELPDESK", "small"), Chip.violet("Group"), Chip.red("direct"),
                Ui.mono("MemberOf", "small", "t-faint"));
        return GlassCard.titled("Reachable objects", "top 4 by criticality", table);
    }
}
