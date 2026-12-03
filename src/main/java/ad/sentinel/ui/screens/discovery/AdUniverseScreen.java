package ad.sentinel.ui.screens.discovery;

import ad.sentinel.service.mock.Lab;
import ad.sentinel.ui.Theme;
import ad.sentinel.ui.components.Chip;
import ad.sentinel.ui.components.FlexRow;
import ad.sentinel.ui.components.GlassCard;
import ad.sentinel.ui.components.Icons;
import ad.sentinel.ui.components.GraphView;
import ad.sentinel.ui.components.Toggle;
import ad.sentinel.ui.components.Ui;
import ad.sentinel.ui.shell.Navigator;
import ad.sentinel.ui.shell.Route;
import ad.sentinel.ui.shell.Screen;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Slider;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;

import java.util.List;
import java.util.Random;

/**
 * AD Universe, from {@code mockups/S-AD-Universe.dc.html}: filter rail, the
 * whole-domain graph and an inspector. The drawn objects sit in the six
 * clusters of the mockup; their positions come from a fixed seed, so the
 * picture is stable between runs without hard-coding 400 coordinates.
 */
public class AdUniverseScreen extends Screen {

    private static final String[][] OBJECT_TYPES = {
            {"Users", "60"}, {"Computers", "4"}, {"Groups", "14"},
            {"Service accounts", "4"}, {"GPOs", "6"}, {"OUs", "5"},
            {"Domain Controllers", "1"}};
    private static final String[] RELATIONSHIPS =
            {"MemberOf", "AdminTo", "HasSession", "GenericAll", "WriteDACL", "Owns", "CanRDP"};

    @Override
    public Route route() {
        return Route.AD_UNIVERSE;
    }

    @Override
    protected String pageTitle() {
        return "AD Universe";
    }

    @Override
    protected String pageSubtitle() {
        return "Every object and relationship in " + Lab.DOMAIN + " as one living graph.";
    }

    @Override
    protected Node[] actions() {
        return new Node[]{
                Toggle.segmented(new String[]{"Graph", "3D", "Tree"}, 0, i -> { }),
                Ui.quiet("Compare snapshots"),
                Ui.action("Paths to Domain Admins")};
    }

    @Override
    protected List<Node> rows() {
        return List.of(row(filterRail(), graphCard(), inspector()));
    }

    /* ------------------------------------------------------------ rail ---- */

    private VBox filterRail() {
        GlassCard types = GlassCard.titled("Object types", null);
        Color[] colors = {Theme.PRIMARY, Theme.TEAL, Theme.VIOLET, Theme.AMBER_DEEP,
                Theme.GREY_MID, Theme.GREY_MID, Theme.RED};
        /* each object type carries its own AD glyph, in the colour its nodes use */
        String[] glyphs = {Icons.USER, Icons.MONITOR, Icons.USERS, Icons.KEY,
                Icons.FILE, Icons.OU, Icons.SERVER};
        for (int i = 0; i < OBJECT_TYPES.length; i++) {
            CheckBox box = new CheckBox();
            box.setSelected(true);
            HBox row = Ui.row(8, box, Icons.icon(glyphs[i], 15, colors[i], 1.9),
                    Ui.lbl(OBJECT_TYPES[i][0], "small"), Ui.grow(),
                    Ui.mono(OBJECT_TYPES[i][1], "small", "t-faint"));
            row.getStyleClass().add("spec-row");
            types.getChildren().add(row);
        }

        GlassCard relations = GlassCard.titled("Relationships", null);
        for (int i = 0; i < RELATIONSHIPS.length; i++) {
            CheckBox box = new CheckBox(RELATIONSHIPS[i]);
            box.setSelected(i < 5);
            box.getStyleClass().add("small");
            relations.getChildren().add(box);
        }

        GlassCard privileged = GlassCard.titled("Only privileged", null);
        privileged.getChildren().add(Toggle.row("Tier 0 and Tier 1", null, new Toggle(false)));

        VBox rail = Ui.col(18, types, relations, privileged);
        FlexRow.setFlex(rail, 0, 230);
        return rail;
    }

    /* ----------------------------------------------------------- graph ---- */

    private VBox graphCard() {
        GraphView graph = new GraphView(460);
        plotClusters(graph);

        Slider timeline = new Slider(0, 2, 2);
        timeline.setBlockIncrement(1);
        timeline.setMajorTickUnit(1);
        timeline.setSnapToTicks(true);
        HBox.setHgrow(timeline, Priority.ALWAYS);
        HBox scrubber = Ui.row(12, Ui.lbl("Timeline", "small"), timeline,
                Ui.mono("1 Dec → 3 Dec", "small", "t-faint"));

        GlassCard card = GlassCard.titledWith(
                "Graph · " + Lab.AD_OBJECTS + " objects · 410 relationships",
                "Click a node to open its profile · scroll to zoom",
                Chip.grey("Snapshot 3 Dec 06:00"),
                graph, scrubber);
        VBox column = Ui.col(18, card);
        FlexRow.setFlex(column, 1, 560);
        return column;
    }

    /**
     * Six clusters of objects with the highlighted john.doe to Domain Admins
     * path, laid out in the 0..1 space {@link GraphView} draws in.
     */
    private void plotClusters(GraphView graph) {
        double[][] centres = {{0.19, 0.42}, {0.47, 0.27}, {0.72, 0.44},
                {0.29, 0.78}, {0.66, 0.78}, {0.86, 0.72}};
        Color[] fills = {Theme.VIOLET, Theme.GREY_MID, Theme.VIOLET,
                Theme.VIOLET, Theme.VIOLET, Theme.GREY_MID};
        Random random = new Random(20261203L);

        for (int cluster = 0; cluster < centres.length; cluster++) {
            String previous = null;
            for (int i = 0; i < 11; i++) {
                String id = "c" + cluster + "n" + i;
                double x = centres[cluster][0] + (random.nextDouble() - 0.5) * 0.13;
                double y = centres[cluster][1] + (random.nextDouble() - 0.5) * 0.19;
                boolean amber = i % 5 == 3;
                graph.node(id, null, x, y, amber ? 4.5 : 5,
                        amber ? Theme.AMBER_DEEP : fills[cluster]);
                if (previous != null) {
                    graph.edge(previous, id, GraphView.EdgeKind.PLAIN);
                }
                if (i > 2 && random.nextBoolean()) {
                    graph.edge("c" + cluster + "n" + random.nextInt(i), id,
                            GraphView.EdgeKind.PLAIN);
                }
                previous = id;
            }
        }

        graph.node(new GraphView.GNode("john.doe", "john.doe", 0.17, 0.78, 8,
                Theme.RED, Color.WHITE, true, "User · risk 82 · 3 paths to Tier 0"));
        graph.node(new GraphView.GNode("hop", null, 0.45, 0.6, 6,
                Theme.AMBER_DEEP, Color.WHITE, false, "helpdesk-03 · WriteDACL"));
        graph.node(new GraphView.GNode("da", "Domain Admins", 0.78, 0.54, 9,
                Theme.RED_DEEP, Color.WHITE, true, "Tier 0 group"));
        graph.edge("john.doe", "hop", GraphView.EdgeKind.OBSERVED);
        graph.edge("hop", "da", GraphView.EdgeKind.OBSERVED);
    }

    /* ------------------------------------------------------- inspector ---- */

    private VBox inspector() {
        GlassCard card = GlassCard.titled("Inspector", null);
        card.getChildren().add(Ui.row(10, Ui.initials("JD", Theme.RED),
                Ui.heading("john.doe", "User · OU=Staff,DC=lab")));
        card.getChildren().addAll(
                Ui.specRow("Risk score", "82 / 100"),
                Ui.specRow("Group memberships", "12"),
                Ui.specRow("Direct privileges", "2"),
                Ui.specRow("Paths to Tier 0", "3"),
                Ui.specRowMono("Last logon", "12:37 · WS03"));

        Button open = Ui.ghost("Open identity profile →");
        open.setOnAction(e -> Navigator.open(Route.IDENTITY_EXPLORER));
        card.getChildren().add(open);

        VBox column = Ui.col(18, card);
        FlexRow.setFlex(column, 0, 280);
        return column;
    }
}
