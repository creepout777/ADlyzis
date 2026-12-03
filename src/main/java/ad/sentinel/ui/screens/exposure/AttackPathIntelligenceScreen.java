package ad.sentinel.ui.screens.exposure;

import ad.sentinel.model.AttackPath;
import ad.sentinel.service.Services;
import ad.sentinel.service.mock.Lab;
import ad.sentinel.ui.Motion;
import ad.sentinel.ui.Theme;
import ad.sentinel.ui.components.Chip;
import ad.sentinel.ui.components.DataTable;
import ad.sentinel.ui.components.GlassCard;
import ad.sentinel.ui.components.ScoreBar;
import ad.sentinel.ui.components.Toggle;
import ad.sentinel.ui.components.Ui;
import ad.sentinel.ui.shell.Route;
import ad.sentinel.ui.shell.Screen;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;

import java.util.List;

/**
 * Attack Path Intelligence, from {@code mockups/S-Attack-Path-Intelligence.dc.html}.
 * Red is an observed path, amber a theoretical one, as the colour rule requires.
 */
public class AttackPathIntelligenceScreen extends Screen {

    private final VBox selected = new VBox(14);

    @Override
    public Route route() {
        return Route.ATTACK_PATH_INTELLIGENCE;
    }

    @Override
    protected String pageTitle() {
        return "Attack Path Intelligence";
    }

    @Override
    protected String pageSubtitle() {
        return Lab.CRITICAL_PATHS + " critical paths end at Tier 0. "
                + "Red paths had suspicious activity, amber paths are only possible.";
    }

    @Override
    protected Node[] actions() {
        return new Node[]{
                Toggle.segmented(new String[]{"Explorer", "Prioritization", "Evolution"}, 0, i -> { }),
                Ui.action("Export")};
    }

    @Override
    protected List<Node> rows() {
        showPath(Services.paths().path("P-01"));
        return List.of(row(selectedCard()), row(pathsCard(), breakdownCard()));
    }

    /* ----------------------------------------------------- chosen path ---- */

    private GlassCard selectedCard() {
        GlassCard card = new GlassCard(14);
        card.getChildren().add(selected);
        card.flex(1, 760);
        return card;
    }

    private void showPath(AttackPath path) {
        boolean observed = "observed".equals(path.kind());
        Color color = observed ? Theme.RED : Theme.AMBER_DEEP;

        HBox header = Ui.cardHeader(path.id() + " · " + shortLabel(path),
                "selected path · " + path.hops() + " hops",
                observed ? Chip.red("observed activity") : Chip.amber("theoretical"));

        HBox chain = new HBox(0);
        chain.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
        for (int i = 0; i < path.nodes().size(); i++) {
            chain.getChildren().add(hop(path, i));
            if (i < path.edgeTypes().size()) {
                chain.getChildren().add(connector(path.edgeTypes().get(i), color, observed));
            }
        }

        selected.getChildren().setAll(header, chain,
                Ui.wrapped("Fix: " + path.fix() + ". " + path.note() + ".", 900, "banner"));
        Motion.enterChildren(selected, 0);
    }

    private String shortLabel(AttackPath path) {
        List<String> nodes = path.nodes();
        return nodes.get(0) + " → " + nodes.get(nodes.size() - 1);
    }

    private Node hop(AttackPath path, int index) {
        boolean last = index == path.nodes().size() - 1;
        String kind = last ? "TIER 0" : switch (index) {
            case 0 -> "USER";
            case 1 -> "GROUP";
            default -> "SERVICE";
        };
        VBox box = Ui.col(2, Ui.lbl(kind, "tiny", "t-faint"),
                Ui.lbl(path.nodes().get(index), "small-bold"));
        box.getStyleClass().add(last ? "chip-red" : "glass-sm");
        box.setPadding(new javafx.geometry.Insets(8, 12, 8, 12));
        return box;
    }

    private Node connector(String edgeType, Color color, boolean observed) {
        Label label = Ui.lbl(edgeType, "tiny", "t-muted");
        javafx.scene.shape.Line line = new javafx.scene.shape.Line(0, 0, 76, 0);
        line.setStroke(color);
        line.setStrokeWidth(2);
        if (observed) {
            Motion.flowObserved(line);
        } else {
            line.getStrokeDashArray().setAll(6.0, 8.0);
            Motion.flowTheoretical(line);
        }
        VBox box = Ui.col(4, label, line);
        box.setAlignment(javafx.geometry.Pos.CENTER);
        box.setPadding(new javafx.geometry.Insets(0, 10, 0, 10));
        return box;
    }

    /* ----------------------------------------------------- paths table ---- */

    private GlassCard pathsCard() {
        DataTable table = new DataTable(
                new String[]{"ID", "Path", "Hops", "Evidence", "Priority", "Detected"},
                new double[]{0.09, 0.36, 0.08, 0.15, 0.2, 0.12});

        for (AttackPath path : Services.paths().paths()) {
            boolean observed = "observed".equals(path.kind());
            table.row(clicked -> showPath(path),
                    Ui.mono(path.id(), "small"),
                    Ui.lbl(path.label(), "small"),
                    Ui.mono(String.valueOf(path.hops()), "small"),
                    observed ? Chip.red("observed") : Chip.amber("theoretical"),
                    ScoreBar.withValue(path.risk(), 90, Ui.risk(path.risk())),
                    Ui.mono(path.detected(), "small", "t-faint"));
        }

        GlassCard card = GlassCard.titled("All paths to Tier 0",
                Lab.CRITICAL_PATHS + " critical (score ≥ 70) · ranked by priority", table);
        card.flex(2, 620);
        return card;
    }

    private GlassCard breakdownCard() {
        GlassCard card = GlassCard.titled("Why P-01 ranks first", null);
        for (String[] factor : Services.paths().priorityBreakdown("P-01")) {
            int score = Integer.parseInt(factor[1]);
            card.getChildren().add(Ui.statRow(factor[0], null,
                    Ui.row(10, ScoreBar.of(score, 110, 6, Ui.risk(score)),
                            Ui.mono(factor[1], "small"))));
        }
        card.flex(1, 340);
        return card;
    }
}
