package ad.sentinel.ui.screens.management;

import ad.sentinel.model.Host;
import ad.sentinel.service.Services;
import ad.sentinel.ui.Theme;
import ad.sentinel.ui.components.Chip;
import ad.sentinel.ui.components.DataTable;
import ad.sentinel.ui.components.GlassCard;
import ad.sentinel.ui.components.Kpi;
import ad.sentinel.ui.components.Ui;
import ad.sentinel.ui.shell.Route;
import ad.sentinel.ui.shell.Screen;
import javafx.scene.Node;
import javafx.scene.layout.HBox;

import java.util.List;

/** Sensor Management, from {@code mockups/S-Sensor-Management.dc.html}. */
public class SensorManagementScreen extends Screen {

    @Override
    public Route route() {
        return Route.SENSOR_MANAGEMENT;
    }

    @Override
    protected String pageTitle() {
        return "Sensor Management";
    }

    @Override
    protected String pageSubtitle() {
        return "Wazuh agents and Sysmon on the lab VMs (VMware, host-only network).";
    }

    @Override
    protected Node[] actions() {
        return new Node[]{Ui.quiet("Agent install guide"), Ui.action("Verify events")};
    }

    @Override
    protected List<Node> rows() {
        return List.of(kpis(), row(agents(), auditPolicy()));
    }

    private Node kpis() {
        var wazuh = Services.wazuh();
        var active = Kpi.text("Agents active", null,
                wazuh.agentsActive() + " / " + wazuh.agentsTotal(),
                Ui.caption("DC01 + 3 clients"), null);
        var sysmon = Kpi.text("Sysmon", null, "4 / 4", null, null);
        var verified = Kpi.text("Events verified", null, "3 / 4",
                Ui.caption("4768 still to add"), Theme.AMBER_DEEP);
        var memory = Kpi.text("VM memory", null, "13 GB",
                Ui.caption("4 + 3×3 + 2 (Kali)"), null);
        return row(active.flex(1, 200), sysmon.flex(1, 200), verified.flex(1, 200), memory.flex(1, 200));
    }

    private GlassCard agents() {
        DataTable table = new DataTable(
                new String[]{"ID", "Host", "OS", "RAM", "Status", "Sysmon", "Events seen", "Last keep-alive"},
                new double[]{0.06, 0.12, 0.19, 0.08, 0.14, 0.11, 0.17, 0.13});

        for (Host host : Services.ad().hosts()) {
            var sensor = Services.wazuh().sensors().stream()
                    .filter(s -> s.host().equals(host.name())).findFirst().orElse(null);
            boolean monitored = sensor != null;
            HBox events = Ui.row(4);
            if (monitored) {
                for (String id : new String[]{"4624", "4625", "4769"}) {
                    events.getChildren().add(Chip.of(id, Chip.Tone.GREY));
                }
            } else {
                events.getChildren().add(Ui.mono("—", "small"));
            }
            table.row(
                    Ui.mono(monitored ? sensor.agentId() : "—", "small"),
                    Ui.bold(host.name()),
                    Ui.lbl(host.os(), "small"),
                    Ui.mono(host.ram(), "small"),
                    monitored ? Chip.badge("active", Chip.Tone.GREEN)
                            : Chip.badge("attacker · no agent", Chip.Tone.RED),
                    monitored ? Chip.badge("Sysmon on", Chip.Tone.BLUE) : Ui.mono("—", "small"),
                    events,
                    Ui.mono(monitored ? sensor.lastKeepAlive() : "—", "small"));
        }

        GlassCard card = GlassCard.titled("Agents", "from the Wazuh manager API", table);
        card.flex(2, 620);
        return card;
    }

    private GlassCard auditPolicy() {
        GlassCard card = GlassCard.titled("Audit policy on DC01", null);
        card.getChildren().addAll(
                policyRow("Logon (4624, 4625)", true),
                policyRow("Kerberos service ticket (4769)", true),
                policyRow("Kerberos authentication (4768)", false),
                policyRow("Security group management", true));
        card.flex(1, 300);
        return card;
    }

    private HBox policyRow(String label, boolean on) {
        HBox row = Ui.row(12, Ui.lbl(label, "small"), Ui.grow(),
                on ? Chip.badge("on", Chip.Tone.GREEN) : Chip.badge("off", Chip.Tone.AMBER));
        row.getStyleClass().add("spec-row");
        return row;
    }
}
