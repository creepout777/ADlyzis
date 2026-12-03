package ad.sentinel.ui.screens.investigation;

import ad.sentinel.model.EvidenceItem;
import ad.sentinel.service.Services;
import ad.sentinel.ui.Theme;
import ad.sentinel.ui.components.Chip;
import ad.sentinel.ui.components.DataTable;
import ad.sentinel.ui.components.FlexRow;
import ad.sentinel.ui.components.GlassCard;
import ad.sentinel.ui.components.Icons;
import ad.sentinel.ui.components.SidePanel;
import ad.sentinel.ui.components.Ui;
import ad.sentinel.ui.shell.Route;
import ad.sentinel.ui.shell.Screen;
import javafx.scene.Node;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.util.List;

/** Evidence Vault, from {@code mockups/S-Evidence-Vault.dc.html}. */
public class EvidenceVaultScreen extends Screen {

    private static final String INCIDENT = "INC-2026-0017";

    private final SidePanel panel = new SidePanel("Select a file to see its hash and custody.");

    @Override
    public Route route() {
        return Route.EVIDENCE_VAULT;
    }

    @Override
    protected String pageTitle() {
        return "Evidence Vault";
    }

    @Override
    protected String pageSubtitle() {
        return "Read-only, hashed evidence attached to investigations.";
    }

    @Override
    protected Node[] actions() {
        return new Node[]{Ui.quiet("Verify hashes"), Ui.action("Add evidence")};
    }

    @Override
    protected List<Node> rows() {
        return List.of(row(filesCard(), rightColumn()));
    }

    private List<EvidenceItem> items() {
        return Services.incidents().evidence().stream()
                .filter(item -> INCIDENT.equals(item.incident()))
                .toList();
    }

    private GlassCard filesCard() {
        DataTable table = new DataTable(
                new String[]{"File", "Type", "Size", "SHA-256", "Collected by", "Time"},
                new double[]{0.3, 0.19, 0.1, 0.15, 0.16, 0.1});
        for (EvidenceItem item : items()) {
            HBox name = Ui.row(8, Icons.icon(Icons.FILE, 16, Theme.FAINT, 1.8),
                    Ui.lbl(item.name(), "small-bold"));
            table.row(clicked -> select(item),
                    name,
                    Ui.lbl(item.kind(), "small"),
                    Ui.mono(item.size(), "small", "t-faint"),
                    Ui.mono(shortHash(item), "small"),
                    Ui.lbl(item.collector(), "small"),
                    Ui.mono(item.collected(), "small", "t-faint"));
        }
        GlassCard card = GlassCard.titled(INCIDENT + " · " + items().size() + " items",
                "SHA-256 checked at every access", table);
        card.flex(2, 620);
        return card;
    }

    private String shortHash(EvidenceItem item) {
        String hash = item.sha256();
        return hash.substring(0, 4) + "…" + hash.substring(hash.length() - 4);
    }

    private VBox rightColumn() {
        select(items().get(0));
        VBox column = Ui.col(18, custodyCard(), panel);
        FlexRow.setFlex(column, 1, 320);
        return column;
    }

    private GlassCard custodyCard() {
        GlassCard card = GlassCard.titled("Chain of custody", null);
        List<EvidenceItem> items = items().stream()
                .sorted((a, b) -> b.collected().compareTo(a.collected()))
                .toList();
        for (EvidenceItem item : items) {
            HBox row = Ui.rowTop(10, Ui.mono(item.collected(), "small", "t-faint"),
                    Ui.wrapped(item.collector() + " collected " + item.name(), 240, "small"));
            row.getStyleClass().add("spec-row");
            card.getChildren().add(row);
        }
        card.getChildren().add(Ui.wrapped("All hashes verified · 09:14", 240, "banner"));
        return card;
    }

    private void select(EvidenceItem item) {
        panel.show(item.name(), item.kind(),
                Ui.row(8, Chip.green(item.chain()), Chip.grey(item.id())),
                Ui.specRow("Size", item.size()),
                Ui.specRow("Incident", item.incident()),
                Ui.specRow("Collected by", item.collector()),
                Ui.specRowMono("Collected at", item.collected()),
                Ui.lbl("SHA-256", "field-label"),
                Ui.wrapped(item.sha256(), 280, "code-block"));
    }
}
