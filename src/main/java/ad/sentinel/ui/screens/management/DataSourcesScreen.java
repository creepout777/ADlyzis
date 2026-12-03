package ad.sentinel.ui.screens.management;

import ad.sentinel.model.DataSourceInfo;
import ad.sentinel.service.Services;
import ad.sentinel.ui.Theme;
import ad.sentinel.ui.components.Charts;
import ad.sentinel.ui.components.Chip;
import ad.sentinel.ui.components.GlassCard;
import ad.sentinel.ui.components.Ui;
import ad.sentinel.ui.shell.Route;
import ad.sentinel.ui.shell.Screen;
import javafx.scene.Node;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;

import java.util.List;

/** Data Sources, from {@code mockups/S-Data-Sources.dc.html}. */
public class DataSourcesScreen extends Screen {

    @Override
    public Route route() {
        return Route.DATA_SOURCES;
    }

    @Override
    protected String pageTitle() {
        return "Data Sources";
    }

    @Override
    protected String pageSubtitle() {
        return "Sysmon and the Wazuh agent run on every Windows machine. "
                + "Sentinel AD reads their events from Wazuh.";
    }

    @Override
    protected Node[] actions() {
        return new Node[]{Ui.action("Add source")};
    }

    @Override
    protected List<Node> rows() {
        return List.of(row(wazuhCard(), rightColumn()));
    }

    private GlassCard wazuhCard() {
        var wazuh = Services.wazuh();

        VBox left = Ui.col(0,
                Ui.specRowMono("Manager API", wazuh.managerUrl()),
                Ui.specRowMono("Indexer", wazuh.indexerUrl()),
                Ui.specRowMono("Alerts index", "wazuh-alerts-*"),
                Ui.specRow("Auth", "API user sentinel-ro · read-only"));
        VBox right = Ui.col(0,
                Ui.specRow("Network", "host-only · no Internet"),
                Ui.specRow("Agents reporting", wazuh.agentsActive() + " / " + wazuh.agentsTotal()),
                Ui.specRowMono("Last alert received", "10:42:07"),
                Ui.specRow("Polling interval", "5 s"));
        var specs = new ad.sentinel.ui.components.FlexRow(18, 18);
        specs.add(left, 1, 260);
        specs.add(right, 1, 260);

        Pane chart = Charts.area(wazuh.eventsPerHour(), Theme.PRIMARY, 110);
        chart.setAccessibleText("Events ingested per hour");

        GlassCard card = GlassCard.titledWith("Wazuh", "the only SIEM connector in version 1",
                Chip.badge("Connected", Chip.Tone.GREEN),
                specs, chart, Charts.axis("08:00", "10:00", "now"),
                Ui.row(8, Ui.quiet("Test connection"), Ui.quiet("Export events for training")));
        card.flex(2, 600);
        return card;
    }

    private VBox rightColumn() {
        GlassCard events = GlassCard.titled("Events collected", "S4 checklist");
        for (String[] type : Services.wazuh().collectedEventTypes()) {
            events.getChildren().add(Ui.statRow(type[0], type[1], type[2],
                    "verified".equals(type[2]) ? Chip.Tone.GREEN : Chip.Tone.AMBER));
        }

        GlassCard other = GlassCard.titled("Other sources", null);
        for (DataSourceInfo source : Services.wazuh().dataSources()) {
            other.getChildren().add(Ui.statRow(source.name(), source.detail(), source.status(),
                    switch (source.tone()) {
                        case "green" -> Chip.Tone.GREEN;
                        case "blue" -> Chip.Tone.BLUE;
                        default -> Chip.Tone.GREY;
                    }));
        }

        VBox column = Ui.col(18, events, other);
        ad.sentinel.ui.components.FlexRow.setFlex(column, 1, 320);
        return column;
    }

}
