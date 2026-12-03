package ad.sentinel.ui.screens.exposure;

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
import javafx.scene.layout.HBox;
import javafx.scene.paint.Color;

import java.util.List;

/** Privilege Monitoring, from {@code mockups/S-Privilege-Monitoring.dc.html}. */
public class PrivilegeMonitoringScreen extends Screen {

    @Override
    public Route route() {
        return Route.PRIVILEGE_MONITORING;
    }

    @Override
    protected String pageTitle() {
        return "Privilege Monitoring";
    }

    @Override
    protected String pageSubtitle() {
        return "Changes to privileged groups, ACLs and AdminSDHolder, "
                + "from events 4728, 4732, 4756 and 5136.";
    }

    @Override
    protected Node[] actions() {
        return new Node[]{Ui.quiet("Baseline"), Ui.action("Alert rules")};
    }

    @Override
    protected List<Node> rows() {
        return List.of(kpis(), row(feedCard(), protectedGroupsCard()));
    }

    private Node kpis() {
        FlexRow row = new FlexRow(18, 18);
        List<String[]> kpis = Services.paths().privilegeKpis();
        Color[] colors = {Theme.TEXT, Theme.AMBER_TEXT, Theme.TEXT, Theme.RED_TEXT};
        for (int i = 0; i < kpis.size(); i++) {
            String[] kpi = kpis.get(i);
            row.add(Kpi.text(kpi[0], i == 1 ? "+2" : null, kpi[1],
                    kpi[2].isEmpty() ? null : Ui.caption(kpi[2]), colors[i]), 1, 220);
        }
        return row;
    }

    private GlassCard feedCard() {
        GlassCard card = GlassCard.titled("Privilege change feed", "newest first");
        for (String[] change : Services.paths().privilegeFeed()) {
            HBox row = Ui.row(12,
                    Ui.mono(change[0], "small", "t-faint"),
                    Chip.badge(change[1], "4756".equals(change[1]) ? Chip.Tone.GREEN
                            : "4732".equals(change[1]) ? Chip.Tone.AMBER : Chip.Tone.RED),
                    Ui.col(2, Ui.lbl(change[2], "small-bold"), Ui.caption(change[3])));
            row.getStyleClass().add("stream-row");
            card.getChildren().add(row);
        }
        card.flex(2, 520);
        return card;
    }

    private GlassCard protectedGroupsCard() {
        DataTable table = new DataTable(new String[]{"Group", "Members", "7 d", "Tier"},
                new double[]{0.4, 0.18, 0.16, 0.26});
        for (String[] group : Services.paths().protectedGroups()) {
            boolean grew = group[2].startsWith("+") && !"+0".equals(group[2]);
            boolean shrank = group[2].startsWith("−");
            table.row(
                    Ui.lbl(group[0], "small"),
                    Ui.mono(group[1], "small"),
                    Chip.badge(group[2], grew ? Chip.Tone.AMBER
                            : shrank ? Chip.Tone.GREEN : Chip.Tone.GREY),
                    Chip.badge(group[3], group[3].endsWith("path")
                            ? Chip.Tone.AMBER : Chip.Tone.RED));
        }
        GlassCard card = GlassCard.titled("Protected groups", null, table);
        card.flex(1, 380);
        return card;
    }
}
