package ad.sentinel.ui.screens.lab;

import ad.sentinel.model.Decoy;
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

/** Identity Deception Lab, from {@code mockups/S-Identity-Deception-Lab.dc.html}. */
public class IdentityDeceptionLabScreen extends Screen {

    @Override
    public Route route() {
        return Route.IDENTITY_DECEPTION_LAB;
    }

    @Override
    protected String pageTitle() {
        return "Identity Deception Lab";
    }

    @Override
    protected String pageSubtitle() {
        return "Decoy identities nobody should ever use. Any touch is a high-priority alert.";
    }

    @Override
    protected Node[] actions() {
        return new Node[]{Ui.action("Deploy decoy")};
    }

    @Override
    protected List<Node> rows() {
        List<Node> rows = new ArrayList<>();
        rows.add(Ui.wrapped("Decoys have no real privileges and expose no real secrets. "
                + "Deploy in the lab or an authorized test domain first.", 1200, "banner"));
        rows.add(kpis());
        rows.add(row(decoysCard(), lastTouchCard()));
        return rows;
    }

    private Node kpis() {
        List<Decoy> decoys = Services.intel().decoys();
        int touches = decoys.stream().mapToInt(Decoy::touches).sum();

        FlexRow row = new FlexRow(18, 18);
        row.add(Kpi.text("Decoys armed", null, String.valueOf(decoys.size()),
                null, Theme.TEXT), 1, 188);
        row.add(Kpi.text("Touches · 30 days", "new", String.valueOf(touches),
                null, Theme.RED_TEXT), 1, 188);
        row.add(Kpi.text("False positives", null, "0",
                Ui.caption("since deployment"), Theme.GREEN_TEXT), 1, 188);
        return row;
    }

    private GlassCard decoysCard() {
        DataTable table = new DataTable(
                new String[]{"Decoy", "Type", "Privileges", "Touches", "Last touch", "State"},
                new double[]{0.22, 0.28, 0.14, 0.1, 0.16, 0.1});
        for (Decoy decoy : Services.intel().decoys()) {
            table.row(Ui.mono(decoy.name(), "small"),
                    Ui.lbl(decoy.kind(), "small"),
                    Chip.green(decoy.placed()),
                    Ui.mono(String.valueOf(decoy.touches()), "small"),
                    Ui.mono(decoy.lastTouch(), "small", "t-faint"),
                    Chip.badge(decoy.state(), "alerting".equals(decoy.state())
                            ? Chip.Tone.RED : Chip.Tone.BLUE));
        }
        GlassCard card = GlassCard.titled("Decoys", null, table);
        card.flex(2, 620);
        return card;
    }

    private GlassCard lastTouchCard() {
        Decoy touched = Services.intel().decoys().stream()
                .filter(decoy -> decoy.touches() > 0)
                .findFirst()
                .orElse(Services.intel().decoys().get(0));

        GlassCard card = GlassCard.titled("Last touch",
                touched.name() + " · " + touched.lastTouch());
        for (String[] fact : Services.intel().lastDecoyTouch()) {
            card.getChildren().add(Ui.specRowMono(fact[0], fact[1]));
        }
        card.getChildren().add(Ui.wrapped("Linked to INC-2026-0012 · closed", 300, "banner"));
        card.flex(1, 320);
        return card;
    }
}
