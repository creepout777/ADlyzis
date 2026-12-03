package ad.sentinel.ui.shell;

import ad.sentinel.service.Services;
import ad.sentinel.ui.Motion;
import ad.sentinel.ui.Theme;
import ad.sentinel.ui.components.GlassCard;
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
                Ui.statusChip(Ui.liveDot(Theme.GREEN), "Wazuh connected", false),
                Ui.statusChip(null, ad.sentinel.service.mock.Lab.DOMAIN_UPPER + " · "
                        + ad.sentinel.service.mock.Lab.DC, false),
                Ui.statusChip(null, "sync " + Services.wazuh().lastSync(), true));
        chips.setAlignment(Pos.CENTER_RIGHT);

        HBox row = new HBox(14, titleBox, searchBox, Ui.grow(), chips, bell());
        row.setAlignment(Pos.CENTER_LEFT);
        getChildren().add(row);
    }

    private Node bell() {
        Button button = Ui.iconButton(Icons.icon(Icons.BELL, 16, Theme.TEXT, 1.9),
                "Notifications, 2 unread");
        Circle badge = new Circle(3.5, Theme.RED);
        StackPane stack = new StackPane(button, badge);
        StackPane.setAlignment(badge, Pos.TOP_RIGHT);
        StackPane.setMargin(badge, new javafx.geometry.Insets(8, 9, 0, 0));
        badge.setMouseTransparent(true);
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
