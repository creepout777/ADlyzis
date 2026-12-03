package ad.sentinel.ui.screens.management;

import ad.sentinel.model.Report;
import ad.sentinel.service.Services;
import ad.sentinel.ui.Theme;
import ad.sentinel.ui.components.Chip;
import ad.sentinel.ui.components.DataTable;
import ad.sentinel.ui.components.FlexRow;
import ad.sentinel.ui.components.GlassCard;
import ad.sentinel.ui.components.Icons;
import ad.sentinel.ui.components.Toggle;
import ad.sentinel.ui.components.Ui;
import ad.sentinel.ui.shell.Route;
import ad.sentinel.ui.shell.Screen;
import javafx.scene.Node;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;

import java.util.List;

/** Reports, from {@code mockups/S-Reports.dc.html}. */
public class ReportsScreen extends Screen {

    @Override
    public Route route() {
        return Route.REPORTS;
    }

    @Override
    protected String pageTitle() {
        return "Reports";
    }

    @Override
    protected String pageSubtitle() {
        return "Generate and schedule reports for management, auditors and your jury.";
    }

    @Override
    protected Node[] actions() {
        return new Node[]{Ui.quiet("New template"), Ui.action("Generate report")};
    }

    @Override
    protected List<Node> rows() {
        return List.of(templateCards(), row(scheduledCard()), row(generatedCard()));
    }

    private Node templateCards() {
        FlexRow row = new FlexRow(18, 18);
        for (String[] template : Services.reports().templates()) {
            GlassCard card = new GlassCard(8);
            StackPane icon = new StackPane(Icons.icon(Icons.FILE, 18, Theme.PRIMARY, 1.8));
            card.getChildren().addAll(
                    icon,
                    Ui.lbl(template[0], "small-bold"),
                    Ui.caption(template[1]),
                    Ui.row(8, Chip.grey(template[2]), Ui.grow(), Ui.quiet("Generate")));
            row.add(card, 1, 250);
        }
        return row;
    }

    private GlassCard scheduledCard() {
        DataTable table = new DataTable(
                new String[]{"Report", "Schedule", "Recipients", "Last sent", "Active"},
                new double[]{0.24, 0.24, 0.24, 0.14, 0.14});
        for (String[] schedule : Services.reports().scheduled()) {
            table.row(Ui.lbl(schedule[0], "small"),
                    Ui.lbl(schedule[1], "small", "t-muted"),
                    Ui.mono(schedule[2], "small", "t-faint"),
                    Ui.mono(schedule[3], "small", "t-faint"),
                    new Toggle("yes".equals(schedule[4])));
        }
        GlassCard card = GlassCard.titled("Scheduled", null, table);
        card.flex(1, 760);
        return card;
    }

    private GlassCard generatedCard() {
        DataTable table = new DataTable(
                new String[]{"ID", "Report", "Period", "Generated", "Size", "State"},
                new double[]{0.14, 0.3, 0.17, 0.17, 0.11, 0.11});
        for (Report report : Services.reports().reports()) {
            table.row(Ui.mono(report.id(), "small"),
                    Ui.lbl(report.title(), "small"),
                    Ui.lbl(report.period(), "small", "t-muted"),
                    Ui.mono(report.created(), "small", "t-faint"),
                    Ui.mono(report.size(), "small", "t-faint"),
                    Chip.badge(report.status(), "ready".equals(report.status())
                            ? Chip.Tone.GREEN : Chip.Tone.AMBER));
        }
        GlassCard card = GlassCard.titled("Generated reports",
                "kept with the evidence vault", table);
        card.flex(1, 760);
        return card;
    }
}
