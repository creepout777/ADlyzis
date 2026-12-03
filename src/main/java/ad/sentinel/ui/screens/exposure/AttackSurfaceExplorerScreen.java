package ad.sentinel.ui.screens.exposure;

import ad.sentinel.service.Services;
import ad.sentinel.ui.Motion;
import ad.sentinel.ui.Theme;
import ad.sentinel.ui.components.Chip;
import ad.sentinel.ui.components.DataTable;
import ad.sentinel.ui.components.FlexRow;
import ad.sentinel.ui.components.GlassCard;
import ad.sentinel.ui.components.Kpi;
import ad.sentinel.ui.components.Toggle;
import ad.sentinel.ui.components.Ui;
import ad.sentinel.ui.shell.Route;
import ad.sentinel.ui.shell.Screen;
import javafx.scene.Node;
import javafx.scene.layout.VBox;

import java.util.List;

/**
 * Attack Surface Explorer, from {@code mockups/S-Attack-Surface-Explorer.dc.html}.
 * The tabs switch between the domain before and after the S10-S12 hardening.
 */
public class AttackSurfaceExplorerScreen extends Screen {

    private final VBox content = new VBox(18);
    private boolean hardened = true;

    @Override
    public Route route() {
        return Route.ATTACK_SURFACE_EXPLORER;
    }

    @Override
    protected String pageTitle() {
        return "Attack Surface Explorer";
    }

    @Override
    protected String pageSubtitle() {
        return "Weaknesses in lab.local, the fixes applied in S10–S12, and proof they work.";
    }

    @Override
    protected Node[] actions() {
        return new Node[]{
                Toggle.segmented(new String[]{"Before hardening", "After hardening"}, 1, index -> {
                    hardened = index == 1;
                    fill();
                }),
                Ui.action("Replay attacks from Kali")};
    }

    @Override
    protected List<Node> rows() {
        fill();
        return List.of(content);
    }

    private void fill() {
        content.getChildren().setAll(kpis(), row(fixesCard(), replayCard()), row(findingsCard()));
        Motion.enterChildren(content, 1);
    }

    private Node kpis() {
        FlexRow row = new FlexRow(18, 18);
        row.add(Kpi.text("Weaknesses found", null, "6",
                Ui.caption("before hardening"), Theme.RED_TEXT), 1, 188);
        row.add(Kpi.text("Fixed", "83%", hardened ? "5" : "0", null, Theme.GREEN_TEXT), 1, 188);
        row.add(Kpi.text("Attacks that still succeed", null, hardened ? "0" : "3",
                Ui.caption("after replay"), hardened ? Theme.GREEN_TEXT : Theme.RED_TEXT), 1, 188);
        row.add(Kpi.text("Attacks detected", null, hardened ? "4 / 4" : "2 / 4",
                Ui.caption("after replay"), hardened ? Theme.GREEN_TEXT : Theme.AMBER_TEXT), 1, 188);
        return row;
    }

    private GlassCard fixesCard() {
        DataTable table = new DataTable(new String[]{"Setting", "Before", "After"},
                new double[]{0.3, 0.33, 0.37});
        for (String[] fix : Services.paths().hardeningFixes()) {
            table.row(Ui.bold(fix[0]),
                    Ui.lbl(fix[1], "small", "t-red"),
                    Ui.lbl(fix[2], "small", hardened ? "t-green" : "t-faint"));
        }
        GlassCard card = GlassCard.titled("Fixes applied", null, table);
        card.flex(1, 460);
        return card;
    }

    private GlassCard replayCard() {
        DataTable table = new DataTable(new String[]{"Attack", "Before", "After"},
                new double[]{0.28, 0.34, 0.38});
        for (String[] attack : Services.paths().attackReplay()) {
            table.row(Ui.bold(attack[0]),
                    Ui.lbl(attack[1], "small", "t-red"),
                    Ui.lbl(attack[2], "small", hardened ? "t-green" : "t-faint"));
        }
        GlassCard card = GlassCard.titled("Attack replay",
                "same scripts from Kali, before vs after", table);
        card.flex(1, 460);
        return card;
    }

    private GlassCard findingsCard() {
        DataTable table = new DataTable(new String[]{"Area", "Finding", "State", "Lab step"},
                new double[]{0.17, 0.45, 0.18, 0.2});
        for (String[] finding : Services.paths().surfaceFindings()) {
            table.row(Ui.bold(finding[0]),
                    Ui.lbl(finding[1], "small"),
                    Chip.badge(finding[2],
                            "open".equals(finding[2]) ? Chip.Tone.RED : Chip.Tone.GREEN),
                    Ui.mono(finding[3], "small", "t-faint"));
        }
        GlassCard card = GlassCard.titled("Weaknesses found",
                "each one maps to a step in the lab build", table);
        card.flex(1, 760);
        return card;
    }
}
