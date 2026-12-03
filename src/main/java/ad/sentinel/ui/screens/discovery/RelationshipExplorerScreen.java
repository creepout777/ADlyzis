package ad.sentinel.ui.screens.discovery;

import ad.sentinel.service.Services;
import ad.sentinel.ui.Theme;
import ad.sentinel.ui.components.Charts;
import ad.sentinel.ui.components.Chip;
import ad.sentinel.ui.components.DataTable;
import ad.sentinel.ui.components.FlexRow;
import ad.sentinel.ui.components.GlassCard;
import ad.sentinel.ui.components.Ui;
import ad.sentinel.ui.shell.Route;
import ad.sentinel.ui.shell.Screen;
import javafx.scene.Node;
import javafx.scene.control.ComboBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;

import java.util.ArrayList;
import java.util.List;

/** Relationship Explorer, from {@code mockups/S-Relationship-Explorer.dc.html}. */
public class RelationshipExplorerScreen extends Screen {

    private static final String[][] QUERY_FIELDS = {
            {"Source", "Group · HELPDESK", "User · john.doe", "Computer · WS03"},
            {"Relationship", "Any dangerous ACL", "MemberOf", "AdminTo", "HasSession"},
            {"Target", "Any Tier 0 object", "Domain Admins", "DC01"},
            {"Depth", "Up to 4 hops", "Up to 2 hops", "Up to 6 hops"}};

    private static final String QUERY =
            "MATCH (s {name:\"HELPDESK\"})-[r:GenericAll|WriteDACL|Owns|AdminTo*1..4]->(t {tier:0})\n"
                    + "  RETURN s, r, t";

    @Override
    public Route route() {
        return Route.RELATIONSHIP_EXPLORER;
    }

    @Override
    protected String pageTitle() {
        return "Relationship Explorer";
    }

    @Override
    protected String pageSubtitle() {
        return "Query who can do what to whom across the domain.";
    }

    @Override
    protected Node[] actions() {
        return new Node[]{Ui.quiet("Saved queries"), Ui.action("Run query")};
    }

    @Override
    protected List<Node> rows() {
        return List.of(row(builderCard()), row(resultsCard(), edgeTypesCard()));
    }

    private GlassCard builderCard() {
        FlexRow fields = new FlexRow(14, 12);
        for (String[] field : QUERY_FIELDS) {
            ComboBox<String> box = new ComboBox<>();
            for (int i = 1; i < field.length; i++) {
                box.getItems().add(field[i]);
            }
            box.getSelectionModel().select(0);
            box.setMaxWidth(Double.MAX_VALUE);
            box.getStyleClass().add("field-shell");
            VBox labelled = Ui.col(6, Ui.lbl(field[0], "field-label"), box);
            fields.add(labelled, 1, 200);
        }

        GlassCard card = GlassCard.titled("Query builder", null, fields,
                Ui.wrapped(QUERY, 900, "code-block"));
        card.flex(1, 760);
        return card;
    }

    private GlassCard resultsCard() {
        DataTable table = new DataTable(
                new String[]{"Source", "Relationship", "Target", "Since", "Evidence"},
                new double[]{0.22, 0.2, 0.24, 0.17, 0.17});
        for (String[] edge : Services.ad().relationshipQuery()) {
            table.row(
                    Ui.lbl(edge[0], "small"),
                    Chip.badge(edge[1], relationTone(edge[1])),
                    Ui.lbl(edge[2], "small"),
                    Ui.mono(edge[3], "small", "t-faint"),
                    Chip.badge(edge[4], switch (edge[4]) {
                        case "observed" -> Chip.Tone.RED;
                        case "new" -> Chip.Tone.BLUE;
                        default -> Chip.Tone.AMBER;
                    }));
        }
        GlassCard card = GlassCard.titled("Results · 6 edges",
                "observed = seen in Wazuh events · theoretical = permission only", table);
        card.flex(2, 620);
        return card;
    }

    private Chip.Tone relationTone(String relationship) {
        return switch (relationship) {
            case "GenericAll", "WriteDACL", "Owns" -> Chip.Tone.AMBER;
            case "HasSession", "AdminTo" -> Chip.Tone.RED;
            default -> Chip.Tone.VIOLET;
        };
    }

    private GlassCard edgeTypesCard() {
        Color[] colors = {Theme.VIOLET, Theme.RED, Theme.RED_DEEP, Theme.AMBER_DEEP,
                Theme.AMBER, Theme.TEAL, Theme.PRIMARY};
        List<Charts.Bar> bars = new ArrayList<>();
        List<String[]> counts = Services.ad().edgeTypeCounts();
        for (int i = 0; i < counts.size(); i++) {
            bars.add(new Charts.Bar(counts.get(i)[0], Double.parseDouble(counts.get(i)[1]),
                    colors[i % colors.length]));
        }
        GlassCard card = GlassCard.titled("Edge types in the domain", null, Charts.hBars(bars, 230));
        card.flex(1, 320);
        return card;
    }
}
