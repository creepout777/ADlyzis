package ad.sentinel.ui.screens.investigation;

import ad.sentinel.service.Services;
import ad.sentinel.service.mock.Lab;
import ad.sentinel.ui.Theme;
import ad.sentinel.ui.components.Charts;
import ad.sentinel.ui.components.Chip;
import ad.sentinel.ui.components.DataTable;
import ad.sentinel.ui.components.FlexRow;
import ad.sentinel.ui.components.GlassCard;
import ad.sentinel.ui.components.ScoreBar;
import ad.sentinel.ui.components.Ui;
import ad.sentinel.ui.shell.Route;
import ad.sentinel.ui.shell.Screen;
import javafx.scene.Node;
import javafx.scene.layout.HBox;

import java.util.ArrayList;
import java.util.List;

/** Credential Threats, from {@code mockups/S-Credential-Threats.dc.html}. */
public class CredentialThreatsScreen extends Screen {

    @Override
    public Route route() {
        return Route.CREDENTIAL_THREATS;
    }

    @Override
    protected String pageTitle() {
        return "Credential Threats";
    }

    @Override
    protected String pageSubtitle() {
        return "The attacks run from Kali, as seen through Wazuh.";
    }

    @Override
    protected Node[] actions() {
        return new Node[]{Ui.quiet("Export"), Ui.action("Hunt now")};
    }

    @Override
    protected List<Node> rows() {
        List<Node> rows = new ArrayList<>();
        rows.add(threatTiles());
        rows.add(Ui.wrapped("AS-REP roasting needs event 4768 (Kerberos TGT). "
                + "Add it to the Wazuh collection next to 4624, 4625 and 4769.", 1200, "banner"));
        rows.add(row(exposedCard(), failedLogonsCard()));
        return rows;
    }

    private Node threatTiles() {
        FlexRow row = new FlexRow(18, 18);
        for (String[] threat : Services.detection().credentialThreats()) {
            GlassCard card = new GlassCard(6);
            card.getStyleClass().remove("card-pad-lg");
            card.getStyleClass().add("kpi-pad");
            HBox head = Ui.row(8, Ui.lbl(threat[0], "kpi-label"), Ui.grow(),
                    Chip.violet(threat[1]));
            var count = Ui.lbl(threat[2], "kpi-value");
            count.setTextFill("Unusual hour / machine".equals(threat[0])
                    ? Theme.AMBER_TEXT : Theme.RED_TEXT);
            card.getChildren().addAll(head, count, Ui.caption(threat[3]));
            row.add(card, 1, 240);
        }
        return row;
    }

    private GlassCard exposedCard() {
        DataTable table = new DataTable(
                new String[]{"Account", "SPN", "Setting", "Password length", "Exposure", "Risk"},
                new double[]{0.14, 0.24, 0.17, 0.15, 0.16, 0.14});
        for (String[] account : Services.detection().exposedAccounts()) {
            boolean hardened = "yes".equals(account[6]);
            int risk = Integer.parseInt(account[5]);
            table.row(
                    Ui.lbl(account[0], "small"),
                    Ui.mono(account[1], "small", "t-faint"),
                    Ui.lbl(account[2], "small", hardened ? "t-green" : "t-red"),
                    Ui.mono(account[3], "small"),
                    hardened ? Chip.green(account[4]) : Chip.red(account[4]),
                    ScoreBar.withValue(risk, 80, Ui.risk(risk)));
        }
        GlassCard card = GlassCard.titled("Exposed accounts", "what the attacks target", table);
        card.flex(2, 620);
        return card;
    }

    private GlassCard failedLogonsCard() {
        GlassCard card = GlassCard.titled("Failed logons · today", "event 4625",
                Charts.area(Services.detection().failedLogonSeries(), Theme.RED, 120),
                Charts.axis("08:00", "10:00", "12:00"),
                Ui.wrapped("10:02: 58 failures on 52 accounts from " + Lab.KALI_IP,
                        420, "banner"));
        card.flex(1, 380);
        return card;
    }
}
