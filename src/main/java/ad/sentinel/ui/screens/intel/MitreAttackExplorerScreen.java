package ad.sentinel.ui.screens.intel;

import ad.sentinel.service.Services;
import ad.sentinel.ui.Theme;
import ad.sentinel.ui.components.Chip;
import ad.sentinel.ui.components.FlexRow;
import ad.sentinel.ui.components.GlassCard;
import ad.sentinel.ui.components.Ui;
import ad.sentinel.ui.shell.Navigator;
import ad.sentinel.ui.shell.Route;
import ad.sentinel.ui.shell.Screen;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** MITRE ATT&amp;CK Explorer, from {@code mockups/S-MITRE-ATTandCK-Explorer.dc.html}. */
public class MitreAttackExplorerScreen extends Screen {

    private final VBox detail = new VBox(0);

    @Override
    public Route route() {
        return Route.MITRE_ATTACK_EXPLORER;
    }

    @Override
    protected String pageTitle() {
        return "MITRE ATT&CK Explorer";
    }

    @Override
    protected String pageSubtitle() {
        return "AD-relevant techniques and how well Sentinel AD detects them today.";
    }

    @Override
    protected Node[] actions() {
        Button open = Ui.action("Open Detection Coverage →");
        open.setOnAction(e -> Navigator.open(Route.DETECTION_COVERAGE));
        return new Node[]{open};
    }

    @Override
    protected List<Node> rows() {
        showKerberoasting();
        return List.of(row(matrixCard()), row(detailCard(), gapsCard()));
    }

    private GlassCard matrixCard() {
        Map<String, VBox> columns = new LinkedHashMap<>();
        int[] counts = new int[3];

        for (String[] technique : Services.detection().attackMatrix()) {
            VBox column = columns.computeIfAbsent(technique[0],
                    tactic -> Ui.col(8, Ui.lbl(tactic, "tiny", "t-faint")));
            column.getChildren().add(tile(technique));
            counts[switch (technique[3]) {
                case "covered" -> 0;
                case "partial" -> 1;
                default -> 2;
            }]++;
        }

        FlexRow matrix = new FlexRow(18, 18);
        for (VBox column : columns.values()) {
            matrix.add(column, 1, 180);
        }

        HBox legend = Ui.row(8,
                Chip.green(counts[0] + " covered"),
                Chip.amber(counts[1] + " partial"),
                Chip.red(counts[2] + " missing"));

        GlassCard card = GlassCard.titledWith("Enterprise matrix · Active Directory view",
                Services.detection().attackMatrix().size() + " techniques", legend, matrix);
        card.flex(1, 760);
        return card;
    }

    private Node tile(String[] technique) {
        VBox tile = Ui.col(2, Ui.mono(technique[1], "tiny"), Ui.wrapped(technique[2], 150, "small"));
        tile.getStyleClass().add(switch (technique[3]) {
            case "covered" -> "chip-green";
            case "partial" -> "chip-amber";
            default -> "chip-red";
        });
        tile.setPadding(new javafx.geometry.Insets(8, 10, 8, 10));
        tile.setOnMouseClicked(e -> showTechnique(technique));
        javafx.scene.control.Tooltip.install(tile,
                Ui.tip(technique[0] + " · " + technique[3]));
        return tile;
    }

    private GlassCard detailCard() {
        GlassCard card = new GlassCard(12);
        card.getChildren().add(detail);
        card.flex(2, 460);
        return card;
    }

    private void showKerberoasting() {
        showTechnique(new String[]{"Credential Access", "T1558.003", "Kerberoasting", "covered"});
    }

    private void showTechnique(String[] technique) {
        VBox facts = new VBox(0);
        if ("T1558.003".equals(technique[1])) {
            facts.getChildren().addAll(
                    Ui.specRow("Detection", "Kerberoasting · RC4 service ticket"),
                    Ui.specRow("Log source", "Windows Security 4769 via Wazuh"),
                    Ui.specRow("Last test", "2 Dec · detected in 4 s"),
                    Ui.specRow("Hits · 30 days", "27"));
        } else {
            facts.getChildren().addAll(
                    Ui.specRow("Tactic", technique[0]),
                    Ui.specRow("Coverage", technique[3]),
                    Ui.specRow("Detection", "covered".equals(technique[3])
                            ? "custom Wazuh rule + model feature"
                            : "partial".equals(technique[3])
                            ? "rule fires, no test on lab data yet" : "no rule yet"),
                    Ui.specRow("Log source", "Windows Security via Wazuh"));
        }

        detail.getChildren().setAll(
                Ui.cardHeader(technique[1] + " · " + technique[2],
                        "selected technique", null),
                facts);
    }

    private GlassCard gapsCard() {
        GlassCard card = GlassCard.titled("Gaps to close next", null);
        for (String gap : Services.detection().coverageGaps()) {
            card.getChildren().add(Ui.wrapped(gap, 320, "banner"));
        }
        card.flex(1, 320);
        return card;
    }
}
