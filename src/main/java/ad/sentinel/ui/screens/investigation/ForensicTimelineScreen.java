package ad.sentinel.ui.screens.investigation;

import ad.sentinel.model.WazuhEvent;
import ad.sentinel.service.Services;
import ad.sentinel.ui.Theme;
import ad.sentinel.ui.components.DataTable;
import ad.sentinel.ui.components.GlassCard;
import ad.sentinel.ui.components.TimelineView;
import ad.sentinel.ui.components.Toggle;
import ad.sentinel.ui.components.Ui;
import ad.sentinel.ui.shell.Route;
import ad.sentinel.ui.shell.Screen;
import javafx.scene.Node;
import javafx.scene.paint.Color;

import java.util.ArrayList;
import java.util.List;

/** Forensic Timeline, from {@code mockups/S-Forensic-Timeline.dc.html}. */
public class ForensicTimelineScreen extends Screen {

    private static final String INCIDENT = "INC-2026-0017";

    @Override
    public Route route() {
        return Route.FORENSIC_TIMELINE;
    }

    @Override
    protected String pageTitle() {
        return "Forensic Timeline";
    }

    @Override
    protected String pageSubtitle() {
        return "Every source on one time axis · " + INCIDENT + " · 08:30 to 09:00 UTC";
    }

    @Override
    protected Node[] actions() {
        return new Node[]{
                Toggle.segmented(new String[]{"30 min", "6 h", "24 h"}, 0, i -> { }),
                Ui.quiet("Export CSV"),
                Ui.action("Pin to incident")};
    }

    @Override
    protected List<Node> rows() {
        return List.of(row(lanesCard()), row(rawEventsCard()));
    }

    /* ----------------------------------------------------------- lanes ---- */

    private GlassCard lanesCard() {
        List<WazuhEvent> events = Services.incidents().timeline(INCIDENT);
        List<TimelineView.Lane> lanes = List.of(
                lane("Windows Security", events, Theme.PRIMARY,
                        event -> event.eventId() >= 4000),
                lane("Sysmon · WS03", events, Theme.TEAL,
                        event -> event.eventId() < 100 && "WS03".equals(event.host())),
                lane("LDAP changes", events, Theme.VIOLET,
                        event -> event.eventId() == 4728 || event.eventId() == 5136),
                lane("Kerberos", events, Theme.AMBER_DEEP,
                        event -> event.eventId() == 4769 || event.eventId() == 4768),
                lane("Sentinel correlation", events, Theme.RED,
                        event -> "high".equals(event.severity())));

        GlassCard card = GlassCard.titled("Signals by source",
                events.size() + " events from 5 sources",
                TimelineView.swimlanes(lanes,
                        new String[]{"08:30", "08:40", "08:50", "09:00"}, 26));
        card.flex(1, 760);
        return card;
    }

    /** One lane, with a marker per matching event placed on the 08:30-09:00 axis. */
    private TimelineView.Lane lane(String label, List<WazuhEvent> events, Color color,
                                   java.util.function.Predicate<WazuhEvent> belongs) {
        List<TimelineView.Marker> markers = new ArrayList<>();
        for (WazuhEvent event : events) {
            if (!belongs.test(event)) {
                continue;
            }
            markers.add(new TimelineView.Marker(position(event.time()),
                    event.time() + " · " + event.name(), color,
                    "high".equals(event.severity())));
        }
        return new TimelineView.Lane(label, markers);
    }

    /** Where a hh:mm:ss time falls in the half-hour window, as 0..1. */
    private double position(String time) {
        String[] parts = time.split(":");
        double minutes = Integer.parseInt(parts[0]) * 60 + Integer.parseInt(parts[1])
                + Integer.parseInt(parts[2]) / 60.0;
        double start = 8 * 60 + 30;
        return Math.max(0, Math.min(1, (minutes - start) / 30.0));
    }

    /* ------------------------------------------------------ raw events ---- */

    private GlassCard rawEventsCard() {
        DataTable table = new DataTable(
                new String[]{"Timestamp", "Event", "Host", "Account", "Key fields"},
                new double[]{0.16, 0.12, 0.1, 0.16, 0.46});
        for (WazuhEvent event : Services.incidents().timeline(INCIDENT)) {
            table.row(Ui.mono(event.time(), "small"),
                    Ui.mono(event.eventId() < 100 ? "Sysmon " + event.eventId()
                            : String.valueOf(event.eventId()), "small"),
                    Ui.lbl(event.host(), "small"),
                    Ui.lbl(event.account(), "small"),
                    Ui.mono(event.detail(), "small", "t-faint"));
        }
        GlassCard card = GlassCard.titled("Raw events",
                "from wazuh-alerts-* · full JSON in Evidence Vault", table);
        card.flex(1, 760);
        return card;
    }
}
