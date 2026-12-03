package ad.sentinel.ui.screens.investigation;

import ad.sentinel.model.Incident;
import ad.sentinel.service.Services;
import ad.sentinel.ui.Motion;
import ad.sentinel.ui.Theme;
import ad.sentinel.ui.components.Chip;
import ad.sentinel.ui.components.DataTable;
import ad.sentinel.ui.components.FlexRow;
import ad.sentinel.ui.components.GlassCard;
import ad.sentinel.ui.components.Kpi;
import ad.sentinel.ui.components.SidePanel;
import ad.sentinel.ui.components.Toggle;
import ad.sentinel.ui.components.Ui;
import ad.sentinel.ui.shell.Navigator;
import ad.sentinel.ui.shell.Route;
import ad.sentinel.ui.shell.Screen;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.util.List;

/** Incidents, from {@code mockups/S-Incidents.dc.html}. */
public class IncidentsScreen extends Screen {

    private static final String[] BOARD_COLUMNS = {"investigating", "contained", "closed"};

    private final SidePanel panel = new SidePanel("Select an incident to see its summary.");
    private final VBox main = new VBox(18);
    private final TextField search = new TextField();
    private boolean board;

    @Override
    public Route route() {
        return Route.INCIDENTS;
    }

    @Override
    protected String pageTitle() {
        return "Incidents";
    }

    @Override
    protected String pageSubtitle() {
        return "Investigations built from correlated Wazuh alerts and identity context.";
    }

    @Override
    protected Node[] actions() {
        return new Node[]{
                Toggle.segmented(new String[]{"List", "Board"}, 0, index -> {
                    board = index == 1;
                    fill();
                }),
                Ui.action("New incident")};
    }

    @Override
    protected List<Node> rows() {
        search.setPromptText("Search incidents…");
        search.getStyleClass().add("field");
        search.textProperty().addListener((o, a, b) -> fill());
        fill();
        return List.of(kpis(), row(mainColumn(), panelColumn()));
    }

    private Node kpis() {
        FlexRow row = new FlexRow(18, 18);
        row.add(Kpi.text("Open", null, String.valueOf(Services.incidents().openCount()),
                null, Theme.TEXT), 1, 200);
        row.add(Kpi.text("High severity", null, "1", Ui.caption("open"), Theme.RED_TEXT), 1, 200);
        row.add(Kpi.text("Mean time to triage", null, "12 min",
                Ui.caption("lab runs"), Theme.PRIMARY_INK), 1, 200);
        row.add(Kpi.text("Closed", null, "3", Ui.caption("contained or closed"), Theme.TEXT), 1, 200);
        return row;
    }

    private VBox mainColumn() {
        VBox column = Ui.col(18, main);
        FlexRow.setFlex(column, 2, 620);
        return column;
    }

    private VBox panelColumn() {
        select(Services.incidents().incident("INC-2026-0017"));
        VBox column = Ui.col(18, panel);
        FlexRow.setFlex(column, 1, 320);
        return column;
    }

    private void fill() {
        main.getChildren().setAll(board ? boardCard() : listCard());
        Motion.enterChildren(main, 1);
    }

    /* ------------------------------------------------------------ list ---- */

    private GlassCard listCard() {
        DataTable table = new DataTable(
                new String[]{"ID", "Title", "Severity", "Status", "Owner", "Age"},
                new double[]{0.18, 0.34, 0.12, 0.16, 0.1, 0.1});
        for (Incident incident : matching()) {
            table.row(clicked -> select(incident),
                    Ui.mono(incident.id(), "small"),
                    Ui.lbl(incident.title(), "small", "t-blue"),
                    Chip.forSeverityBadge(incident.severity()),
                    Chip.badge(status(incident), statusTone(incident)),
                    Ui.initials("SA", Theme.GREY_MID),
                    Ui.mono(Services.incidents().age(incident.id()), "small", "t-faint"));
        }

        HBox header = Ui.row(12, Ui.cardTitle("All incidents"), Ui.grow(), search);
        GlassCard card = new GlassCard(12);
        card.getChildren().addAll(header, table);
        return card;
    }

    private List<Incident> matching() {
        String query = search.getText() == null ? "" : search.getText().trim().toLowerCase();
        return Services.incidents().incidents().stream()
                .filter(incident -> query.isEmpty()
                        || incident.title().toLowerCase().contains(query)
                        || incident.id().toLowerCase().contains(query))
                .toList();
    }

    /* ----------------------------------------------------------- board ---- */

    private Node boardCard() {
        FlexRow columns = new FlexRow(18, 18);
        for (String status : BOARD_COLUMNS) {
            List<Incident> incidents = matching().stream()
                    .filter(incident -> status.equals(incident.status()))
                    .toList();

            GlassCard column = new GlassCard(10);
            column.getChildren().add(Ui.row(8,
                    Ui.lbl(capitalised(status), "card-title"),
                    Chip.grey(String.valueOf(incidents.size()))));
            for (Incident incident : incidents) {
                VBox tile = Ui.col(4, Ui.mono(incident.id(), "small"),
                        Ui.wrapped(incident.title(), 260, "small-bold"));
                tile.getStyleClass().add("glass-sm");
                tile.setPadding(new javafx.geometry.Insets(10, 12, 10, 12));
                tile.setOnMouseClicked(e -> select(incident));
                Motion.hoverLift(tile);
                column.getChildren().add(tile);
            }
            columns.add(column, 1, 280);
        }
        return columns;
    }

    private String capitalised(String word) {
        return Character.toUpperCase(word.charAt(0)) + word.substring(1);
    }

    /* ------------------------------------------------------ side panel ---- */

    private void select(Incident incident) {
        Button story = Ui.ghost("Open attack story →");
        story.setOnAction(e -> Navigator.open(Route.ATTACK_STORY_RECONSTRUCTION));

        panel.show(incident.id(), incident.title(),
                Ui.row(8, Chip.forSeverityBadge(incident.severity()),
                        Chip.badge(status(incident), statusTone(incident))),
                Ui.wrapped(incident.summary(), 300, "small", "t-muted"),
                Ui.specRow("Account", incident.account()),
                Ui.specRow("Host", incident.host()),
                Ui.specRowMono("Opened", incident.opened()),
                Ui.specRowMono("Last update", incident.updated()),
                Ui.specRow("Detections", String.valueOf(incident.detections())),
                Ui.specRow("Evidence items", String.valueOf(incident.evidence())),
                story);
    }

    private String status(Incident incident) {
        return capitalised(incident.status());
    }

    private Chip.Tone statusTone(Incident incident) {
        return switch (incident.status()) {
            case "investigating" -> Chip.Tone.BLUE;
            case "contained" -> Chip.Tone.AMBER;
            default -> Chip.Tone.GREY;
        };
    }
}
