package ad.sentinel.ui.screens.detection;

import ad.sentinel.service.Services;
import ad.sentinel.ui.Motion;
import ad.sentinel.ui.Theme;
import ad.sentinel.ui.components.Charts;
import ad.sentinel.ui.components.Chip;
import ad.sentinel.ui.components.FlexRow;
import ad.sentinel.ui.components.GlassCard;
import ad.sentinel.ui.components.ScoreBar;
import ad.sentinel.ui.components.Ui;
import ad.sentinel.ui.components.Toggle;
import ad.sentinel.ui.shell.Route;
import ad.sentinel.ui.shell.Screen;
import javafx.scene.Node;
import javafx.scene.layout.VBox;

import java.util.List;

/** Behavior Analytics, from {@code mockups/S-Behavior-Analytics.dc.html}. */
public class BehaviorAnalyticsScreen extends Screen {

    private static final String[] ACCOUNTS = {"m.ouali", "john.doe", "svc-sql"};
    private static final String[] DAYS = {"Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun"};

    private final VBox content = new VBox(18);
    private String account = ACCOUNTS[0];

    @Override
    public Route route() {
        return Route.BEHAVIOR_ANALYTICS;
    }

    @Override
    protected String pageTitle() {
        return "Behavior Analytics";
    }

    @Override
    protected String pageSubtitle() {
        return "Per-identity baselines learned from 30 days of Wazuh events.";
    }

    @Override
    protected Node[] actions() {
        return new Node[]{
                Toggle.segmented(ACCOUNTS, 0, index -> {
                    account = ACCOUNTS[index];
                    fill();
                }),
                Ui.quiet("Change identity")};
    }

    @Override
    protected List<Node> rows() {
        fill();
        return List.of(content);
    }

    private void fill() {
        content.getChildren().setAll(
                row(heatmapCard(), deviationCard()),
                row(peerCard(), signalsCard()));
        Motion.enterChildren(content, 1);
    }

    /* -------------------------------------------------------- heat map ---- */

    private GlassCard heatmapCard() {
        String[] hours = new String[24];
        for (int hour = 0; hour < 24; hour++) {
            hours[hour] = String.format("%02d:00", hour);
        }

        VBox grid = Charts.heatmap(DAYS, hours,
                Services.detection().weeklyLogons(account), Theme.PRIMARY,
                Theme.RED, Services.detection().weeklyAnomalies(account), 15, 4);

        GlassCard card = GlassCard.titled("Authentication heatmap · " + account,
                "logons per hour · last 7 days · red = outside baseline",
                Charts.axis("0", "3", "6", "9", "12", "15", "18", "21"),
                grid,
                Ui.wrapped(anomalyNote(), 620, "banner"));
        card.flex(2, 620);
        return card;
    }

    private String anomalyNote() {
        return switch (account) {
            case "john.doe" -> "Friday 08:00: first logon from WS03, a machine this account "
                    + "has never used in 30 days of baseline.";
            case "svc-sql" -> "Thursday 10:00: service ticket encryption fell back to RC4, "
                    + "never seen for this account in 30 days of baseline.";
            default -> "Thursday 02:00–04:00: 2 logons to DC01 from WS02, "
                    + "never seen in 30 days of baseline.";
        };
    }

    /* ------------------------------------------------------- deviation ---- */

    private GlassCard deviationCard() {
        List<String[]> factors = Services.detection().deviationFactors(account);
        int score = (int) Math.round(factors.stream()
                .mapToInt(factor -> Integer.parseInt(factor[1]))
                .average()
                .orElse(0) * 1.2);

        GlassCard card = GlassCard.titled("Deviation score", "vs own baseline",
                Charts.ring(score, 130, 12, Ui.risk(score),
                        Ui.lbl(String.valueOf(score), "kpi-value")));
        for (String[] factor : factors) {
            int value = Integer.parseInt(factor[1]);
            card.getChildren().add(Ui.statRow(factor[0], null,
                    Ui.row(10, ScoreBar.of(value, 110, 6, Ui.risk(value)),
                            Ui.mono(factor[1], "small"))));
        }
        card.flex(1, 300);
        return card;
    }

    /* ------------------------------------------------------------ peer ---- */

    private GlassCard peerCard() {
        GlassCard card = GlassCard.titled(
                "Peer group · " + Services.detection().peerGroup(account),
                account + " vs median colleague");
        for (String[] row : Services.detection().peerComparison(account)) {
            double value = Double.parseDouble(row[1]);
            double scale = Double.parseDouble(row[2]);
            boolean peer = row[0].startsWith("Peer");
            card.getChildren().add(Ui.statRow(row[0], null,
                    Ui.row(10, ScoreBar.of(value / scale * 100, 160, 8,
                                    peer ? Theme.GREY_MID : Theme.PRIMARY),
                            Ui.mono(row[1], "small"))));
        }
        card.flex(1, 360);
        return card;
    }

    /* --------------------------------------------------------- signals ---- */

    private GlassCard signalsCard() {
        GlassCard card = GlassCard.titled("Signals combined", "one anomaly is not a compromise");
        int present = 0;
        for (String[] signal : Services.detection().combinedSignals(account)) {
            boolean seen = !signal[1].isEmpty();
            present += seen ? 1 : 0;
            card.getChildren().add(Ui.statRow(signal[0], null,
                    Ui.row(8, seen ? Chip.red("seen") : Chip.grey("none"),
                            Ui.mono(seen ? signal[1] : "none", "small"))));
        }
        card.getChildren().add(Ui.wrapped(present + " of 4 signals present → "
                + (present >= 3 ? "investigation suggested" : "keep watching"), 420, "banner"));
        card.flex(1, 360);
        return card;
    }
}
