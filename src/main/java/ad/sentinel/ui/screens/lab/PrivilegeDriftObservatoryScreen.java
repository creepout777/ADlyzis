package ad.sentinel.ui.screens.lab;

import ad.sentinel.service.Services;
import ad.sentinel.ui.Motion;
import ad.sentinel.ui.Theme;
import ad.sentinel.ui.components.Charts;
import ad.sentinel.ui.components.Chip;
import ad.sentinel.ui.components.DataTable;
import ad.sentinel.ui.components.GlassCard;
import ad.sentinel.ui.components.ScoreBar;
import ad.sentinel.ui.components.Toggle;
import ad.sentinel.ui.components.Ui;
import ad.sentinel.ui.shell.Route;
import ad.sentinel.ui.shell.Screen;
import javafx.scene.Node;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Line;

import java.util.List;

/** Privilege Drift Observatory, from {@code mockups/S-Privilege-Drift-Observatory.dc.html}. */
public class PrivilegeDriftObservatoryScreen extends Screen {

    private static final String[][] CHAIN = {
            {"IDENTITY", "m.ouali"}, {"CHANGE", "Finance-Leads"},
            {"RELATIONSHIP", "IT-Support"}, {"EXPOSURE", "DC01"}};
    private static final String[] LINKS = {"added to", "nested in", "CanRDP"};

    @Override
    public Route route() {
        return Route.PRIVILEGE_DRIFT_OBSERVATORY;
    }

    @Override
    protected String pageTitle() {
        return "Privilege Drift Observatory";
    }

    @Override
    protected String pageSubtitle() {
        return "How identities quietly gain privileges over time.";
    }

    @Override
    protected Node[] actions() {
        return new Node[]{Toggle.segmented(new String[]{"7 days", "30 days", "90 days"}, 1, i -> { })};
    }

    @Override
    protected List<Node> rows() {
        return List.of(row(driftCard()), row(largestDriftsCard()));
    }

    private GlassCard driftCard() {
        HBox chain = new HBox(0);
        chain.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
        for (int i = 0; i < CHAIN.length; i++) {
            VBox step = Ui.col(2, Ui.lbl(CHAIN[i][0], "tiny", "t-faint"),
                    Ui.lbl(CHAIN[i][1], "small-bold"));
            step.getStyleClass().add(i == CHAIN.length - 1 ? "chip-red" : "glass-sm");
            step.setPadding(new javafx.geometry.Insets(8, 12, 8, 12));
            chain.getChildren().add(step);
            if (i < LINKS.length) {
                chain.getChildren().add(link(LINKS[i]));
            }
        }

        GlassCard card = GlassCard.titled("m.ouali · drift over 3 weeks",
                "drift index 68 / 100",
                chain,
                Charts.area(Services.paths().driftSeries("m.ouali"), Theme.AMBER_DEEP, 120),
                Charts.axis("12 Nov", "24 Nov", "3 Dec"));
        card.flex(1, 760);
        return card;
    }

    private Node link(String label) {
        Line line = new Line(0, 0, 76, 0);
        line.setStroke(Theme.AMBER_DEEP);
        line.setStrokeWidth(2);
        line.getStrokeDashArray().setAll(6.0, 8.0);
        Motion.flowTheoretical(line);
        VBox box = Ui.col(4, Ui.lbl(label, "tiny", "t-muted"), line);
        box.setAlignment(javafx.geometry.Pos.CENTER);
        box.setPadding(new javafx.geometry.Insets(0, 10, 0, 10));
        return box;
    }

    private GlassCard largestDriftsCard() {
        DataTable table = new DataTable(
                new String[]{"Identity", "Drift index", "Gained", "Over", "Assessment"},
                new double[]{0.2, 0.24, 0.2, 0.16, 0.2});
        for (String[] drift : Services.paths().largestDrifts()) {
            int index = Integer.parseInt(drift[1]);
            table.row(Ui.lbl(drift[0], "small"),
                    ScoreBar.withValue(index, 90, Ui.risk(index)),
                    Ui.lbl(drift[2], "small", "t-muted"),
                    Ui.lbl(drift[3], "small", "t-muted"),
                    Chip.badge(drift[4], switch (drift[4]) {
                        case "suspicious" -> Chip.Tone.RED;
                        case "accidental?" -> Chip.Tone.AMBER;
                        default -> Chip.Tone.GREEN;
                    }));
        }
        GlassCard card = GlassCard.titled("Largest drifts", "30 days", table);
        card.flex(1, 760);
        return card;
    }
}
