package ad.sentinel.ui.screens.discovery;

import ad.sentinel.model.Host;
import ad.sentinel.service.Services;
import ad.sentinel.service.mock.Lab;
import ad.sentinel.ui.Theme;
import ad.sentinel.ui.components.Chip;
import ad.sentinel.ui.components.DataTable;
import ad.sentinel.ui.components.FlexRow;
import ad.sentinel.ui.components.GlassCard;
import ad.sentinel.ui.components.Kpi;
import ad.sentinel.ui.components.ScoreBar;
import ad.sentinel.ui.components.SidePanel;
import ad.sentinel.ui.components.Ui;
import ad.sentinel.ui.shell.Navigator;
import ad.sentinel.ui.shell.Route;
import ad.sentinel.ui.shell.Screen;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.layout.VBox;

import java.util.List;

/** Device Explorer, from {@code mockups/S-Device-Explorer.dc.html}. */
public class DeviceExplorerScreen extends Screen {

    private final SidePanel panel = new SidePanel("Select a machine to see its agent and activity.");

    @Override
    public Route route() {
        return Route.DEVICE_EXPLORER;
    }

    @Override
    protected String pageTitle() {
        return "Device Explorer";
    }

    @Override
    protected String pageSubtitle() {
        return "The lab machines on the private host-only network " + Lab.SUBNET + ".";
    }

    @Override
    protected Node[] actions() {
        return new Node[]{Ui.action("Export CSV")};
    }

    @Override
    protected List<Node> rows() {
        return List.of(kpis(), row(machinesCard(), detailColumn()));
    }

    private Node kpis() {
        FlexRow row = new FlexRow(18, 18);
        row.add(Kpi.text("Domain machines", null, "4", Ui.caption("DC01 + 3 clients"), Theme.TEXT), 1, 188);
        row.add(Kpi.text("Wazuh agents active", null, "4 / 4", Ui.caption("full coverage"), Theme.GREEN_TEXT), 1, 188);
        row.add(Kpi.text("Sysmon installed", null, "4 / 4", null, Theme.GREEN_TEXT), 1, 188);
        row.add(Kpi.text("Attacker host", null, "1", Ui.caption("Kali · " + Lab.KALI_IP), Theme.RED_TEXT), 1, 188);
        return row;
    }

    private GlassCard machinesCard() {
        DataTable table = new DataTable(
                new String[]{"Host", "OS", "Role / OU", "IP", "Status", "Sysmon", "Tier", "Risk"},
                new double[]{0.09, 0.16, 0.15, 0.14, 0.15, 0.1, 0.07, 0.14});

        for (Host host : Services.ad().hosts()) {
            boolean kali = !host.monitored();
            table.row(clicked -> select(host),
                    Ui.bold(host.name()),
                    Ui.lbl(host.os(), "small"),
                    Ui.lbl(host.role(), "small", "t-faint"),
                    Ui.mono(host.ip(), "small"),
                    kali ? Chip.badge("attacker · not monitored", Chip.Tone.RED)
                            : Chip.badge("Wazuh active", Chip.Tone.GREEN),
                    kali ? Ui.lbl("—", "small", "t-faint") : Chip.badge("Sysmon on", Chip.Tone.BLUE),
                    kali ? Ui.lbl("—", "small", "t-faint")
                            : Chip.badge(tier(host), "DC01".equals(host.name())
                                    ? Chip.Tone.RED : Chip.Tone.GREY),
                    kali ? Ui.lbl("—", "small", "t-faint")
                            : ScoreBar.withValue(host.risk(), 90, Ui.risk(host.risk())));
        }

        GlassCard card = GlassCard.titled("Machines", null, table);
        card.flex(2, 640);
        return card;
    }

    private String tier(Host host) {
        return "DC01".equals(host.name()) ? "T0" : "T2";
    }

    private VBox detailColumn() {
        select(Services.ad().host("WS03"));
        VBox column = Ui.col(18, panel);
        FlexRow.setFlex(column, 1, 320);
        return column;
    }

    private void select(Host host) {
        if (!host.monitored()) {
            panel.show(host.name(), "attacker host",
                    Ui.row(8, Chip.red("not domain-joined"), Chip.grey("no agent")),
                    Ui.specRowMono("IP address", host.ip()),
                    Ui.specRow("RAM", host.ram()),
                    Ui.specRow("Seen through", "DC01 security events only"),
                    note(host.notes()[0]));
            return;
        }

        Button open = Ui.ghost("Open in AD Universe →");
        open.setOnAction(e -> Navigator.open(Route.AD_UNIVERSE));

        panel.show(host.name(), "selected device",
                Ui.row(8, Chip.grey("Tier " + tier(host).substring(1)),
                        Chip.green("Agent active"), Chip.blue("Sysmon on")),
                Ui.specRowMono("Wazuh agent ID", host.agentId()),
                Ui.specRowMono("IP address", host.ip()),
                Ui.specRow("RAM", host.ram()),
                Ui.specRowMono("Last keep-alive", host.lastSeen()),
                Ui.specRow("Users seen", usersSeen(host)),
                note(host.notes()[0]),
                open);
    }

    private String usersSeen(Host host) {
        return "WS03".equals(host.name()) ? "john.doe, m.ouali" : host.lastUser();
    }

    private Node note(String text) {
        return Ui.wrapped(text, 300, "code-block");
    }
}
