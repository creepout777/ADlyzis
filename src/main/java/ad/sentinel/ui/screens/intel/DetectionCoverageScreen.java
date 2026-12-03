package ad.sentinel.ui.screens.intel;

import ad.sentinel.service.Services;
import ad.sentinel.ui.Theme;
import ad.sentinel.ui.components.Charts;
import ad.sentinel.ui.components.Chip;
import ad.sentinel.ui.components.DataTable;
import ad.sentinel.ui.components.GlassCard;
import ad.sentinel.ui.components.ScoreBar;
import ad.sentinel.ui.components.Ui;
import ad.sentinel.ui.shell.Route;
import ad.sentinel.ui.shell.Screen;
import javafx.scene.Node;
import javafx.scene.layout.HBox;

import java.util.List;

/** Detection Coverage, from {@code mockups/S-Detection-Coverage.dc.html}. */
public class DetectionCoverageScreen extends Screen {

    @Override
    public Route route() {
        return Route.DETECTION_COVERAGE;
    }

    @Override
    protected String pageTitle() {
        return "Detection Coverage";
    }

    @Override
    protected String pageSubtitle() {
        return "Sentinel AD knows its own limits: what is monitored, tested and still missing.";
    }

    @Override
    protected Node[] actions() {
        return new Node[]{Ui.quiet("Run all tests"), Ui.action("Export matrix")};
    }

    @Override
    protected List<Node> rows() {
        return List.of(row(donutCard(), logSourcesCard()), row(coverageCard()));
    }

    private GlassCard donutCard() {
        int covered = 0;
        int partial = 0;
        int missing = 0;
        for (String[] technique : Services.detection().attackMatrix()) {
            switch (technique[3]) {
                case "covered" -> covered++;
                case "partial" -> partial++;
                default -> missing++;
            }
        }
        int total = covered + partial + missing;
        int percent = Math.round(covered * 100f / total);

        var donut = Charts.donut(List.of(
                        new Charts.Slice("Covered and tested", covered, Theme.GREEN),
                        new Charts.Slice("Partial", partial, Theme.AMBER_DEEP),
                        new Charts.Slice("Missing", missing, Theme.RED)),
                140, 14,
                Ui.col(0, Ui.lbl(percent + "%", "kpi-value"), Ui.caption("fully covered")));

        GlassCard card = new GlassCard(14);
        card.getChildren().addAll(
                Ui.row(18, donut, Ui.col(8,
                        Ui.statRow("Covered and tested", null, Chip.green(String.valueOf(covered))),
                        Ui.statRow("Partial", null, Chip.amber(String.valueOf(partial))),
                        Ui.statRow("Missing", null, Chip.red(String.valueOf(missing))))));
        card.flex(1, 420);
        return card;
    }

    private GlassCard logSourcesCard() {
        GlassCard card = GlassCard.titled("Log sources needed", null);
        for (String[] source : Services.detection().logSources()) {
            double percent = Double.parseDouble(source[1]);
            card.getChildren().add(Ui.statRow(source[0], null,
                    Ui.row(10, ScoreBar.of(percent, 140, 6,
                                    percent >= 99 ? Theme.GREEN : Theme.RED),
                            Ui.mono(source[1], "small"))));
        }
        card.flex(1, 420);
        return card;
    }

    private GlassCard coverageCard() {
        DataTable table = new DataTable(
                new String[]{"Technique", "MITRE", "Detection rule", "Log source",
                        "Status", "Last test"},
                new double[]{0.2, 0.14, 0.24, 0.18, 0.12, 0.12});
        for (String[] row : Services.detection().coverageRows()) {
            table.row(Ui.bold(row[0]),
                    Chip.violet(row[1]),
                    Ui.lbl(row[2], "small"),
                    Ui.mono(row[3], "small", "t-faint"),
                    Chip.badge(row[4], switch (row[4]) {
                        case "Tested" -> Chip.Tone.GREEN;
                        case "Active" -> Chip.Tone.BLUE;
                        case "Partial" -> Chip.Tone.AMBER;
                        default -> Chip.Tone.RED;
                    }),
                    Ui.mono(row[5], "small", "t-faint"));
        }
        GlassCard card = GlassCard.titled("Technique coverage",
                "rules, log sources and test status", table);
        card.flex(1, 760);
        return card;
    }
}
