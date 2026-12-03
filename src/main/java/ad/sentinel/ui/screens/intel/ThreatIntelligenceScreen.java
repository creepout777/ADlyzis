package ad.sentinel.ui.screens.intel;

import ad.sentinel.service.Services;
import ad.sentinel.ui.Theme;
import ad.sentinel.ui.components.Chip;
import ad.sentinel.ui.components.DataTable;
import ad.sentinel.ui.components.FlexRow;
import ad.sentinel.ui.components.GlassCard;
import ad.sentinel.ui.components.Kpi;
import ad.sentinel.ui.components.Ui;
import ad.sentinel.ui.shell.Route;
import ad.sentinel.ui.shell.Screen;
import javafx.scene.Node;

import java.util.ArrayList;
import java.util.List;

/** Threat Intelligence, from {@code mockups/S-Threat-Intelligence.dc.html}. */
public class ThreatIntelligenceScreen extends Screen {

    @Override
    public Route route() {
        return Route.THREAT_INTELLIGENCE;
    }

    @Override
    protected String pageTitle() {
        return "Threat Intelligence";
    }

    @Override
    protected String pageSubtitle() {
        return "Offline lab: a local list of indicators, imported by hand. No Internet feeds.";
    }

    @Override
    protected Node[] actions() {
        return new Node[]{Ui.quiet("Import list"), Ui.action("Match now")};
    }

    @Override
    protected List<Node> rows() {
        List<Node> rows = new ArrayList<>();
        rows.add(Ui.wrapped("The lab network has no Internet access, "
                + "so indicators are loaded from a local file.", 1200, "banner"));
        rows.add(kpis());
        rows.add(row(matchesCard(), techniquesCard()));
        return rows;
    }

    private Node kpis() {
        FlexRow row = new FlexRow(18, 18);
        row.add(Kpi.text("Indicators loaded", null, "40", Ui.caption("local list"), Theme.TEXT), 1, 220);
        row.add(Kpi.text("Matches · today", null, "312",
                Ui.caption("all from Kali"), Theme.RED_TEXT), 1, 220);
        row.add(Kpi.text("Techniques tracked", null, "4",
                Ui.caption("the S5–S6 attacks"), Theme.TEXT), 1, 220);
        return row;
    }

    private GlassCard matchesCard() {
        DataTable table = new DataTable(
                new String[]{"Indicator", "Type", "Context", "Matches", "Seen in"},
                new double[]{0.24, 0.14, 0.26, 0.18, 0.18});
        for (String[] indicator : Services.intel().indicators()) {
            boolean hit = indicator[3].startsWith("0") ? false : true;
            table.row(Ui.mono(indicator[0], "small"),
                    Chip.grey(indicator[1]),
                    Ui.lbl(indicator[2], "small"),
                    Chip.badge(indicator[3], indicator[3].startsWith("via") ? Chip.Tone.AMBER
                            : hit ? Chip.Tone.RED : Chip.Tone.GREEN),
                    Ui.mono(indicator[4], "small", "t-faint"));
        }
        GlassCard card = GlassCard.titled("Indicator matches", null, table);
        card.flex(2, 620);
        return card;
    }

    private GlassCard techniquesCard() {
        GlassCard card = GlassCard.titled("Techniques in this lab", null);
        for (String[] technique : Services.intel().labTechniques()) {
            card.getChildren().add(Ui.statRow(technique[0], null, Chip.violet(technique[1])));
        }
        card.flex(1, 320);
        return card;
    }
}
