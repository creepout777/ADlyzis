package ad.sentinel.ui.screens.management;

import ad.sentinel.service.Services;
import ad.sentinel.ui.Motion;
import ad.sentinel.ui.Theme;
import ad.sentinel.ui.components.Chip;
import ad.sentinel.ui.components.DataTable;
import ad.sentinel.ui.components.GlassCard;
import ad.sentinel.ui.components.Icons;
import ad.sentinel.ui.components.Toggle;
import ad.sentinel.ui.components.Ui;
import ad.sentinel.ui.shell.Route;
import ad.sentinel.ui.shell.Screen;
import javafx.scene.Node;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

import java.util.ArrayList;
import java.util.List;

/**
 * Settings &amp; RBAC, from {@code mockups/S-Settings-and-RBAC.dc.html}. The tabs
 * are real: Roles shows the permission matrix with the audit log and general
 * cards underneath, as pictured, and the other three swap the content.
 */
public class SettingsRbacScreen extends Screen {

    private final VBox content = new VBox(18);
    private final List<javafx.scene.control.Button> tabs = new ArrayList<>();

    @Override
    public Route route() {
        return Route.SETTINGS_RBAC;
    }

    @Override
    protected String pageTitle() {
        return "Settings & RBAC";
    }

    @Override
    protected String pageSubtitle() {
        return "Roles mapped to AD groups, and an audit trail of every action in Sentinel AD.";
    }

    @Override
    protected Node[] actions() {
        return new Node[]{tabList(), Ui.action("Add role")};
    }

    @Override
    protected List<Node> rows() {
        showRoles();
        return List.of(content);
    }

    private Node tabList() {
        HBox list = new HBox(4);
        list.getStyleClass().add("segmented");
        list.setAccessibleRole(javafx.scene.AccessibleRole.TAB_PANE);
        String[] names = {"Roles", "Users", "Audit log", "General"};
        Runnable[] handlers = {this::showRoles, this::showUsers, this::showAuditLog, this::showGeneral};
        for (int i = 0; i < names.length; i++) {
            int index = i;
            javafx.scene.control.Button tab = new javafx.scene.control.Button(names[i]);
            tab.getStyleClass().add("segment");
            tab.setAccessibleRole(javafx.scene.AccessibleRole.TOGGLE_BUTTON);
            if (i == 0) {
                tab.getStyleClass().add("segment-active");
            }
            tab.setOnAction(e -> {
                tabs.forEach(t -> t.getStyleClass().remove("segment-active"));
                tabs.get(index).getStyleClass().add("segment-active");
                handlers[index].run();
            });
            tabs.add(tab);
            list.getChildren().add(tab);
        }
        return list;
    }

    /* ------------------------------------------------------------ tabs ---- */

    private void showRoles() {
        content.getChildren().setAll(row(matrixCard()), row(auditCard(4), generalCard()));
        Motion.enterChildren(content, 1);
    }

    private void showUsers() {
        DataTable table = new DataTable(new String[]{"User", "Account", "Role", "State"},
                new double[]{0.3, 0.3, 0.25, 0.15});
        for (String[] user : Services.settings().users()) {
            table.row(Ui.bold(user[0]), Ui.mono(user[1], "small"), Ui.lbl(user[2], "small"),
                    Chip.badge(user[3], "active".equals(user[3]) ? Chip.Tone.GREEN : Chip.Tone.GREY));
        }
        GlassCard card = GlassCard.titled("Console users", "signed in with their AD account", table);
        card.flex(1, 620);
        content.getChildren().setAll(row(card), row(auditCard(4), generalCard()));
        Motion.enterChildren(content, 1);
    }

    private void showAuditLog() {
        content.getChildren().setAll(row(auditCard(Integer.MAX_VALUE)));
        Motion.enterChildren(content, 1);
    }

    private void showGeneral() {
        content.getChildren().setAll(row(generalCard(), preferencesCard()));
        Motion.enterChildren(content, 1);
    }

    /* ----------------------------------------------------------- cards ---- */

    private GlassCard matrixCard() {
        List<String> permissions = Services.settings().permissionNames();
        String[] headers = new String[permissions.size() + 1];
        double[] weights = new double[permissions.size() + 1];
        headers[0] = "Role";
        weights[0] = 0.19;
        for (int i = 0; i < permissions.size(); i++) {
            headers[i + 1] = permissions.get(i);
            weights[i + 1] = 0.135;
        }

        DataTable table = new DataTable(headers, weights, 8);
        for (String[] role : Services.settings().rolePermissionMatrix()) {
            Node[] cells = new Node[role.length];
            cells[0] = Ui.bold(role[0]);
            for (int i = 1; i < role.length; i++) {
                cells[i] = "yes".equals(role[i]) ? allowed() : denied();
            }
            table.row(cells);
        }
        GlassCard card = GlassCard.titled("Role permissions",
                "each role is mapped to an AD security group", table);
        card.flex(1, 760);
        return card;
    }

    private Node allowed() {
        StackPane mark = new StackPane(Icons.icon(Icons.CHECK, 12, Theme.GREEN_TEXT, 3));
        mark.setAccessibleText("allowed");
        javafx.scene.control.Tooltip.install(mark, Ui.tip("allowed"));
        return mark;
    }

    private Node denied() {
        var dash = Ui.colorBlock(Theme.BORDER_2, 10, 2, 1);
        StackPane holder = new StackPane(dash);
        holder.setAccessibleText("not allowed");
        javafx.scene.control.Tooltip.install(holder, Ui.tip("not allowed"));
        return holder;
    }

    private GlassCard auditCard(int limit) {
        GlassCard card = GlassCard.titled("Audit log", "immutable · retained 1 year");
        List<String[]> entries = Services.settings().auditLog();
        for (int i = 0; i < Math.min(limit, entries.size()); i++) {
            String[] entry = entries.get(i);
            String tail = entry[3] == null || entry[3].isEmpty() ? "" : " · " + entry[3];
            HBox row = Ui.rowTop(10, Ui.mono(entry[0], "small", "t-faint"),
                    Ui.wrapped(entry[1] + " " + entry[2] + tail, 520, "small"));
            row.getStyleClass().add("spec-row");
            card.getChildren().add(row);
        }
        card.flex(2, 420);
        return card;
    }

    private GlassCard generalCard() {
        GlassCard card = GlassCard.titled("General", null);
        for (String[] setting : Services.settings().general()) {
            card.getChildren().add(Ui.specRow(setting[0], setting[1]));
        }

        Toggle reduceMotion = new Toggle(Motion.reduced());
        reduceMotion.onProperty().bindBidirectional(Motion.reduceMotionProperty());
        reduceMotion.setAccessibleText("Reduce motion");
        javafx.scene.control.Tooltip.install(reduceMotion, Ui.tip("Turns every animation off"));
        card.getChildren().add(Toggle.row("Reduce motion",
                "stops the drifting background, chart draw-in and page transitions", reduceMotion));

        card.flex(1, 320);
        return card;
    }

    private GlassCard preferencesCard() {
        GlassCard card = GlassCard.titled("Collection preferences", "retention and polling");
        for (String[] preference : Services.settings().preferences()) {
            card.getChildren().add(Ui.specRow(preference[0], preference[1]));
        }
        card.flex(1, 320);
        return card;
    }
}
