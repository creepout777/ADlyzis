package ad.sentinel.ui.shell;

import ad.sentinel.service.Services;
import ad.sentinel.ui.Motion;
import ad.sentinel.ui.Theme;
import ad.sentinel.ui.components.GlassCard;
import ad.sentinel.ui.components.GlassPopover;
import ad.sentinel.ui.components.Icons;
import ad.sentinel.ui.components.Ui;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyCodeCombination;
import javafx.scene.input.KeyCombination;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Circle;

/**
 * Glass top bar: breadcrumb and screen title (cross-faded on navigation), the
 * search field with its &#8984;K hint, the connection chips and the notification bell.
 */
public class TopBar extends GlassCard {

    private final Label eyebrow = Ui.lbl("", "topbar-eyebrow");
    private final Label title = Ui.lbl("", "topbar-title");
    private final VBox titleBox = new VBox(0, eyebrow, title);
    private final TextField search = new TextField();

    public TopBar() {
        super(0);
        getStyleClass().remove("card-pad-lg");
        getStyleClass().add("topbar");
        setMinHeight(64);

        titleBox.setAlignment(Pos.CENTER_LEFT);
        titleBox.setMinWidth(170);

        search.setPromptText("Search identities, hosts, groups…");
        search.getStyleClass().add("search-field");
        search.setAccessibleText("Search");
        HBox.setHgrow(search, Priority.ALWAYS);
        HBox searchBox = new HBox(8, Icons.icon(Icons.SEARCH, 15, Theme.FAINT, 2), search, Ui.kbd("⌘K"));
        searchBox.setAlignment(Pos.CENTER_LEFT);
        searchBox.getStyleClass().add("search-box");
        searchBox.setMaxWidth(400);
        HBox.setHgrow(searchBox, Priority.SOMETIMES);

        HBox chips = new HBox(6,
                Ui.statusChip(null, "sync " + Services.wazuh().lastSync(), true));
        chips.setAlignment(Pos.CENTER_RIGHT);

        HBox row = new HBox(14, titleBox, searchBox, Ui.grow(), chips, help(), bell());
        row.setAlignment(Pos.CENTER_LEFT);
        getChildren().add(row);
    }

    private Circle unreadDot;

    /** "?" button: a frosted help popover. */
    private Node help() {
        Button button = Ui.iconButton(Icons.icon(Icons.HELP, 16, Theme.TEXT, 1.9), "Help");
        button.setOnAction(e -> {
            GlassPopover[] owner = new GlassPopover[1];
            VBox list = new VBox(2,
                    GlassPopover.header("HELP", null),
                    GlassPopover.item(Icons.FILE, "User guide",
                            "What each screen shows and where its data comes from", null, owner),
                    GlassPopover.item(Icons.SEARCH, "Keyboard shortcuts",
                            "Ctrl+K search  ·  Alt+← back", null, owner),
                    GlassPopover.item(Icons.GRAPH, "Colour rule",
                            "Red observed  ·  amber theoretical  ·  green removed", null, owner),
                    GlassPopover.divider(),
                    GlassPopover.item(Icons.SHIELD, "About ADlyzis", null, () -> about(button), owner));
            owner[0] = GlassPopover.below(button, list, 320);
        });
        return button;
    }

    private void about(Node anchor) {
        GlassPopover[] owner = new GlassPopover[1];
        Button close = Ui.action("Close");
        close.setOnAction(e -> owner[0].close());
        HBox lockup = ad.sentinel.ui.components.Logo.lockup();
        VBox box = new VBox(12,
                lockup,
                Ui.lbl("Active Directory threat detection for lab.local", "popover-item-title"),
                Ui.wrapped("Reads Windows security events from Wazuh and the directory over LDAP, "
                        + "then scores identities, maps attack paths and tracks incidents.", 380,
                        "popover-item-caption"),
                Ui.lbl("Version 0.1 · frontend preview (mock data)", "popover-item-caption"),
                new HBox(Ui.grow(), close));
        box.setPadding(new javafx.geometry.Insets(18, 18, 12, 18));
        owner[0] = GlassPopover.modal(anchor, box, 440);
    }

    /** Bell with an unread dot; opens a frosted notifications popover. */
    private Node bell() {
        Button button = Ui.iconButton(Icons.icon(Icons.BELL, 16, Theme.TEXT, 1.9),
                "Notifications, 2 unread");
        unreadDot = new Circle(3.5, Theme.RED);
        StackPane stack = new StackPane(button, unreadDot);
        StackPane.setAlignment(unreadDot, Pos.TOP_RIGHT);
        StackPane.setMargin(unreadDot, new javafx.geometry.Insets(8, 9, 0, 0));
        unreadDot.setMouseTransparent(true);

        button.setOnAction(e -> {
            GlassPopover[] owner = new GlassPopover[1];
            Button markRead = new Button("Mark all read");
            markRead.getStyleClass().add("link");
            markRead.setOnAction(ev -> {
                unreadDot.setVisible(false);
                button.setTooltip(Ui.tip("Notifications"));
                owner[0].close();
            });
            boolean unread = unreadDot.isVisible();
            HBox first = GlassPopover.item(Icons.KEY, "Kerberoasting pattern on svc-sql",
                    "14 service tickets (4769) from WS01 · INC-2026-0017 · 2 min ago",
                    () -> Navigator.open(Route.INCIDENTS), owner);
            HBox second = GlassPopover.item(Icons.USERS, "john.doe added to Domain Admins",
                    "Group change 4728 on DC01 · 14 min ago",
                    () -> Navigator.open(Route.PRIVILEGE_MONITORING), owner);
            if (unread) {
                first.getStyleClass().add("popover-unread");
                second.getStyleClass().add("popover-unread");
            }
            VBox list = new VBox(2,
                    GlassPopover.header("NOTIFICATIONS", unread ? markRead : null),
                    first, second,
                    GlassPopover.divider(),
                    GlassPopover.item(Icons.CHECK, "Sensor WS01 back online",
                            "Wazuh agent reconnected · 1 h ago",
                            () -> Navigator.open(Route.SENSOR_MANAGEMENT), owner),
                    GlassPopover.item(Icons.FILE, "Weekly report ready",
                            "Identity risk summary · yesterday",
                            () -> Navigator.open(Route.REPORTS), owner));
            owner[0] = GlassPopover.below(button, list, 360);
        });
        return stack;
    }

    /** Cross-fades the breadcrumb and title to a new route. */
    public void show(Route route) {
        Motion.crossFade(titleBox, () -> {
            eyebrow.setText(route.eyebrow());
            title.setText(route.title());
        });
    }

    /** Lets the scene route &#8984;K / Ctrl+K to the search field. */
    public void installSearchShortcut(javafx.scene.Scene scene) {
        scene.getAccelerators().put(
                new KeyCodeCombination(KeyCode.K, KeyCombination.SHORTCUT_DOWN), search::requestFocus);
    }
}
