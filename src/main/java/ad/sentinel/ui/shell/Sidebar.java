package ad.sentinel.ui.shell;

import ad.sentinel.model.SessionUser;
import ad.sentinel.ui.Motion;
import ad.sentinel.ui.Theme;
import ad.sentinel.ui.components.GlassCard;
import ad.sentinel.ui.components.Icons;
import ad.sentinel.ui.components.Ui;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;

import java.util.EnumMap;
import java.util.Map;
import java.util.function.Consumer;

/**
 * Glass sidebar: account button on top, then the eight groups. The active item is
 * a white pill that slides to the clicked item instead of jumping.
 */
public class Sidebar extends GlassCard {

    private static final double ITEM_HEIGHT = 31;

    private final Map<Route, Button> items = new EnumMap<>(Route.class);
    private final Map<Route, Circle> dots = new EnumMap<>(Route.class);
    private final Region pill = new Region();
    private final Pane itemLayer = new Pane();
    private final VBox groups = new VBox(14);
    private Route active;

    public Sidebar(SessionUser user, int incidentBadge, Consumer<Route> onNavigate) {
        super(14);
        getStyleClass().remove("card-pad-lg");
        getStyleClass().add("sidebar");
        /* 236 cut off the longest route names ("Attack Story Reconstruction",
           "AI Investigation Assistant", "Privilege Drift Observatory"); 268 fits
           every one of them at the nav font size. */
        setMinWidth(268);
        setPrefWidth(268);
        setMaxWidth(268);

        getChildren().add(accountButton(user));

        pill.getStyleClass().add("nav-pill");
        pill.setPrefHeight(ITEM_HEIGHT);
        pill.setMinHeight(ITEM_HEIGHT);
        pill.setManaged(false);
        pill.setVisible(false);

        for (NavGroup group : NavGroup.values()) {
            VBox section = new VBox(1);
            section.getChildren().add(groupLabel(group));
            for (Route route : Route.values()) {
                if (route.group() != group) {
                    continue;
                }
                Button item = navItem(route, incidentBadge, onNavigate);
                items.put(route, item);
                section.getChildren().add(item);
            }
            groups.getChildren().add(section);
        }

        itemLayer.getChildren().addAll(pill, groups);
        groups.layoutXProperty().set(0);
        groups.prefWidthProperty().bind(itemLayer.widthProperty());
        groups.minHeightProperty().bind(groups.prefHeightProperty());
        itemLayer.prefHeightProperty().bind(groups.heightProperty());
        itemLayer.minHeightProperty().bind(groups.heightProperty());
        pill.prefWidthProperty().bind(itemLayer.widthProperty());

        ScrollPane scroller = new ScrollPane(itemLayer);
        scroller.setFitToWidth(true);
        scroller.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scroller.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        scroller.getStyleClass().add("nav-scroll");
        VBox.setVgrow(scroller, Priority.ALWAYS);
        getChildren().add(scroller);
    }

    private Node accountButton(SessionUser user) {
        StackPane avatar = avatar(40);
        Label name = Ui.lbl(user.displayName(), "account-name");
        Label detail = Ui.lbl(user.accountLine(), "account-detail");
        detail.setMaxWidth(120);
        VBox text = new VBox(0, name, detail);
        text.setAlignment(Pos.CENTER_LEFT);
        HBox content = new HBox(10, avatar, text, Ui.grow(),
                Icons.icon(Icons.CHEVRON_DOWN, 14, Theme.FAINT, 2));
        content.setAlignment(Pos.CENTER_LEFT);

        Button button = new Button();
        button.setGraphic(content);
        button.getStyleClass().add("account-button");
        button.setMaxWidth(Double.MAX_VALUE);
        button.setAccessibleText("Account menu for " + user.displayName());
        button.setTooltip(Ui.tip(user.account() + " · " + user.role()));
        content.prefWidthProperty().bind(button.widthProperty().subtract(22));

        javafx.scene.control.ContextMenu menu = new javafx.scene.control.ContextMenu(
                new javafx.scene.control.MenuItem(user.displayName() + " · " + user.role()),
                new javafx.scene.control.MenuItem("Switch to Tier 1 view"),
                new javafx.scene.control.MenuItem("Sign out"));
        button.setOnAction(e -> menu.show(button, javafx.geometry.Side.BOTTOM, 0, 6));
        return button;
    }

    /** Default Windows-style grey avatar. */
    public static StackPane avatar(double size) {
        Circle base = new Circle(size / 2, Color.web("#E3E6EB"));
        Circle head = new Circle(size * 0.175, Color.web("#A6ADB8"));
        head.setTranslateY(-size * 0.11);
        javafx.scene.shape.Arc body = new javafx.scene.shape.Arc(0, size * 0.42, size * 0.34, size * 0.26,
                0, 180);
        body.setType(javafx.scene.shape.ArcType.ROUND);
        body.setFill(Color.web("#A6ADB8"));
        Group person = new Group(head, body);
        Circle status = new Circle(5.5, Theme.GREEN);
        status.setStroke(Color.WHITE);
        status.setStrokeWidth(2);

        StackPane stack = new StackPane(base, person, status);
        StackPane.setAlignment(status, Pos.BOTTOM_RIGHT);
        stack.setMinSize(size, size);
        stack.setPrefSize(size, size);
        stack.setMaxSize(size, size);
        Circle clip = new Circle(size / 2, size / 2, size / 2);
        StackPane inner = new StackPane(base, person);
        inner.setClip(clip);
        stack.getChildren().setAll(inner, status);
        return stack;
    }

    private Node groupLabel(NavGroup group) {
        HBox box = new HBox(7, Icons.icon(group.iconPath(), 12, Theme.MUTED, 1.9),
                Ui.lbl(group.label().toUpperCase(), "nav-group-label"));
        box.setAlignment(Pos.CENTER_LEFT);
        box.setPadding(new Insets(0, 10, 4, 10));
        return box;
    }

    private Button navItem(Route route, int incidentBadge, Consumer<Route> onNavigate) {
        Circle dot = new Circle(3, Theme.PRIMARY);
        dot.setOpacity(0);
        dots.put(route, dot);

        Label label = new Label(route.title());
        HBox content = new HBox(9, dot, label);
        content.setAlignment(Pos.CENTER_LEFT);
        if (route == Route.INCIDENTS && incidentBadge > 0) {
            content.getChildren().addAll(Ui.grow(), Ui.lbl(String.valueOf(incidentBadge), "nav-badge"));
        }

        Button button = new Button();
        button.setGraphic(content);
        button.getStyleClass().add("nav-item");
        button.setMaxWidth(Double.MAX_VALUE);
        button.setMinHeight(ITEM_HEIGHT);
        button.setPrefHeight(ITEM_HEIGHT);
        button.setAlignment(Pos.CENTER_LEFT);
        button.setOnAction(e -> onNavigate.accept(route));
        content.prefWidthProperty().bind(button.widthProperty().subtract(22));
        return button;
    }

    /** Moves the pill and the blue dot to the new route. */
    public void setActive(Route route) {
        if (route == null || !items.containsKey(route)) {
            return;
        }
        if (active != null) {
            items.get(active).getStyleClass().remove("nav-item-selected");
            dots.get(active).setOpacity(0);
        }
        active = route;
        Button item = items.get(route);
        item.getStyleClass().add("nav-item-selected");
        dots.get(route).setOpacity(1);

        javafx.application.Platform.runLater(() -> {
            double y = yInLayer(item);
            if (!pill.isVisible()) {
                pill.setVisible(true);
                pill.setLayoutY(0);
                pill.setTranslateY(y);
            } else {
                Motion.slideTo(pill, y);
            }
        });
    }

    private double yInLayer(Node item) {
        double y = 0;
        Node node = item;
        while (node != null && node != itemLayer) {
            y += node.getBoundsInParent().getMinY();
            node = node.getParent();
        }
        return y;
    }

}
