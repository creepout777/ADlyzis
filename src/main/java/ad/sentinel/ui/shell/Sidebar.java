package ad.sentinel.ui.shell;

import ad.sentinel.model.SessionUser;
import ad.sentinel.ui.Motion;
import ad.sentinel.ui.Theme;
import ad.sentinel.ui.components.GlassCard;
import ad.sentinel.ui.components.Icons;
import ad.sentinel.ui.components.Logo;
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

    private static final double ITEM_HEIGHT = 34;

    private final Map<Route, Button> items = new EnumMap<>(Route.class);
    private final Map<Route, Node> glyphs = new EnumMap<>(Route.class);
    private final Region pill = new Region();
    private final Pane itemLayer = new Pane();
    private final VBox groups = new VBox(14);
    private Route active;
    private final Map<NavGroup, VBox> bodies = new EnumMap<>(NavGroup.class);
    private final Map<NavGroup, javafx.scene.Node> chevrons = new EnumMap<>(NavGroup.class);
    private final Map<NavGroup, Boolean> open = new EnumMap<>(NavGroup.class);

    public Sidebar(SessionUser user, int incidentBadge, Consumer<Route> onNavigate, Runnable onSignOut) {
        super(14);
        getStyleClass().remove("card-pad-lg");
        getStyleClass().add("sidebar");
        /* 236 cut off the longest route names ("Attack Story Reconstruction",
           "AI Investigation Assistant", "Privilege Drift Observatory"); 252 fits
           every one of them at the nav font size. */
        setMinWidth(272);
        setPrefWidth(272);
        setMaxWidth(272);

        HBox brand = Logo.lockup();
        brand.setPadding(new Insets(2, 6, 4, 6));
        getChildren().addAll(brand, accountButton(user, onSignOut));

        pill.getStyleClass().add("nav-pill");
        pill.setPrefHeight(ITEM_HEIGHT);
        pill.setMinHeight(ITEM_HEIGHT);
        pill.setManaged(false);
        pill.setVisible(false);

        for (NavGroup group : NavGroup.values()) {
            VBox body = new VBox(1);
            for (Route route : Route.values()) {
                if (route.group() != group) {
                    continue;
                }
                Button item = navItem(route, incidentBadge, onNavigate);
                items.put(route, item);
                body.getChildren().add(item);
            }
            bodies.put(group, body);
            VBox section = new VBox(1, groupLabel(group), body);
            groups.getChildren().add(section);
            /* the sliding pill sits outside the sections, so it follows their height */
            body.heightProperty().addListener((o, a, b) -> placePill(false));
            setExpanded(group, group == NavGroup.values()[0], false);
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

    private Node accountButton(SessionUser user, Runnable onSignOut) {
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

        button.setOnAction(e -> {
            ad.sentinel.ui.components.GlassPopover[] owner = new ad.sentinel.ui.components.GlassPopover[1];
            VBox list = new VBox(2,
                    ad.sentinel.ui.components.GlassPopover.header(user.account().toUpperCase(), null),
                    ad.sentinel.ui.components.GlassPopover.item(Icons.USER, user.displayName(),
                            user.role(), null, owner));
            if (onSignOut == null) {
                list.getChildren().add(ad.sentinel.ui.components.GlassPopover.item(Icons.EYE,
                        "Switch to Tier 1 view", "See the app with Tier 1 permissions", null, owner));
            }
            list.getChildren().addAll(
                    ad.sentinel.ui.components.GlassPopover.divider(),
                    ad.sentinel.ui.components.GlassPopover.item(Icons.LOCK, "Sign out", null, onSignOut, owner));
            owner[0] = ad.sentinel.ui.components.GlassPopover.belowLeft(button, list, 240);
        });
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

    /** The group heading is a dropdown toggle: click to open it and close the others. */
    private Node groupLabel(NavGroup group) {
        Node chevron = Icons.icon(Icons.CHEVRON_RIGHT, 12, Theme.FAINT, 2.2);
        chevrons.put(group, chevron);
        HBox box = new HBox(10, groupBadge(group),
                Ui.lbl(group.label().toUpperCase(), "nav-group-label"), Ui.grow(), chevron);
        box.setAlignment(Pos.CENTER_LEFT);
        box.setPadding(new Insets(6, 10, 6, 10));
        box.getStyleClass().add("nav-group-header");
        box.setCursor(javafx.scene.Cursor.HAND);
        box.setOnMouseClicked(e -> {
            boolean opening = !open.getOrDefault(group, false);
            if (opening) {
                for (NavGroup other : NavGroup.values()) {
                    if (other != group) {
                        setExpanded(other, false, true);
                    }
                }
            }
            setExpanded(group, opening, true);
        });
        return box;
    }

    /** Opens or closes one group, sliding the body by its height and turning the chevron. */
    private void setExpanded(NavGroup group, boolean expand, boolean animate) {
        if (open.getOrDefault(group, !expand) == expand && animate) {
            return;
        }
        open.put(group, expand);
        VBox body = bodies.get(group);
        Node chevron = chevrons.get(group);
        double full = body.getChildren().size() * ITEM_HEIGHT + Math.max(0, body.getChildren().size() - 1);
        javafx.scene.shape.Rectangle clip = new javafx.scene.shape.Rectangle();
        clip.widthProperty().bind(body.widthProperty());
        clip.heightProperty().bind(body.heightProperty());
        body.setClip(clip);

        if (!animate || Motion.reduced()) {
            body.setMinHeight(expand ? Region.USE_COMPUTED_SIZE : 0);
            body.setPrefHeight(expand ? Region.USE_COMPUTED_SIZE : 0);
            body.setMaxHeight(expand ? Region.USE_COMPUTED_SIZE : 0);
            chevron.setRotate(expand ? 90 : 0);
            return;
        }
        body.setMinHeight(0);
        body.setMaxHeight(Region.USE_PREF_SIZE);
        double from = expand ? 0 : full;
        double to = expand ? full : 0;
        body.setPrefHeight(from);
        javafx.animation.Timeline t = new javafx.animation.Timeline(
                new javafx.animation.KeyFrame(javafx.util.Duration.ZERO,
                        new javafx.animation.KeyValue(body.prefHeightProperty(), from),
                        new javafx.animation.KeyValue(chevron.rotateProperty(), expand ? 0 : 90)),
                new javafx.animation.KeyFrame(javafx.util.Duration.millis(240),
                        new javafx.animation.KeyValue(body.prefHeightProperty(), to,
                                javafx.animation.Interpolator.EASE_BOTH),
                        new javafx.animation.KeyValue(chevron.rotateProperty(), expand ? 90 : 0,
                                javafx.animation.Interpolator.EASE_BOTH)));
        t.setOnFinished(e -> {
            if (expand) {
                body.setPrefHeight(Region.USE_COMPUTED_SIZE);
                body.setMaxHeight(Region.USE_COMPUTED_SIZE);
            }
        });
        t.play();
    }

    private Button navItem(Route route, int incidentBadge, Consumer<Route> onNavigate) {
        Node glyph = Icons.icon(iconFor(route), 16, Theme.MUTED, 1.9);
        glyphs.put(route, glyph);

        Label label = new Label(route.title());
        HBox content = new HBox(10, glyphSlot(glyph), label);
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

    /** Fixed-size cell so every label starts at the same x whatever the glyph's shape. */
    private static StackPane glyphSlot(Node glyph) {
        StackPane slot = new StackPane(glyph);
        slot.setMinSize(18, 18);
        slot.setPrefSize(18, 18);
        slot.setMaxSize(18, 18);
        return slot;
    }

    /** Group icon: a bigger glyph on a soft tinted tile. */
    private static Node groupBadge(NavGroup group) {
        StackPane tile = new StackPane(Icons.icon(group.iconPath(), 18, Theme.PRIMARY, 2));
        tile.setMinSize(30, 30);
        tile.setPrefSize(30, 30);
        tile.setMaxSize(30, 30);
        tile.setStyle("-fx-background-color: rgba(21,101,192,0.12); -fx-background-radius: 9;");
        return tile;
    }

    private static void tint(Node glyph, Color color) {
        if (glyph instanceof Group g && !g.getChildren().isEmpty()
                && g.getChildren().get(0) instanceof javafx.scene.shape.Shape shape) {
            shape.setStroke(color);
        }
    }

    private static String iconFor(Route route) {
        return switch (route) {
            case COMMAND_CENTER -> Icons.CMD;
            case LIVE_THREAT_MONITOR -> Icons.PULSE;
            case AD_UNIVERSE -> Icons.DOMAIN;
            case IDENTITY_EXPLORER -> Icons.USER;
            case DEVICE_EXPLORER -> Icons.MONITOR;
            case RELATIONSHIP_EXPLORER -> Icons.NETWORK;
            case DETECTION_ENGINE -> Icons.SHIELD;
            case BEHAVIOR_ANALYTICS -> Icons.GRAPH;
            case CREDENTIAL_THREATS -> Icons.KEY;
            case PRIVILEGE_MONITORING -> Icons.EYE;
            case ATTACK_PATH_INTELLIGENCE -> Icons.EXPOSURE;
            case BLAST_RADIUS_SIMULATOR -> Icons.TARGET;
            case TEMPORAL_GRAPH -> Icons.CLOCK;
            case ATTACK_SURFACE_EXPLORER -> Icons.SERVER;
            case INCIDENTS -> Icons.ALERT;
            case ATTACK_STORY_RECONSTRUCTION -> Icons.FILE;
            case FORENSIC_TIMELINE -> Icons.SEARCH;
            case EVIDENCE_VAULT -> Icons.LOCK;
            case AI_INVESTIGATION_ASSISTANT -> Icons.SPARK;
            case THREAT_INTELLIGENCE -> Icons.INTELLIGENCE;
            case MITRE_ATTACK_EXPLORER -> Icons.FILTER;
            case DETECTION_COVERAGE -> Icons.CHECK;
            case ATTACK_SIMULATION -> Icons.PLAY;
            case IDENTITY_DECEPTION_LAB -> Icons.USERS;
            case PRIVILEGE_DRIFT_OBSERVATORY -> Icons.REFRESH;
            case REPORTS -> Icons.DOWNLOAD;
            case DATA_SOURCES -> Icons.DATABASE;
            case SENSOR_MANAGEMENT -> Icons.BUILDING;
            case SETTINGS_RBAC -> Icons.MANAGEMENT;
            default -> Icons.CMD;
        };
    }

    /** Moves the pill and tints the active icon to the new route. */
    public void setActive(Route route) {
        if (route == null || !items.containsKey(route)) {
            return;
        }
        if (active != null) {
            items.get(active).getStyleClass().remove("nav-item-selected");
            tint(glyphs.get(active), Theme.MUTED);
        }
        active = route;
        if (!open.getOrDefault(route.group(), false)) {
            for (NavGroup other : NavGroup.values()) {
                setExpanded(other, other == route.group(), true);
            }
        }
        Button item = items.get(route);
        item.getStyleClass().add("nav-item-selected");
        tint(glyphs.get(route), Theme.PRIMARY);

        placePill(true);
    }

    /** Puts the pill behind the active item; hidden while its group is closed. */
    private void placePill(boolean animate) {
        if (active == null) {
            return;
        }
        javafx.application.Platform.runLater(() -> {
            Button item = items.get(active);
            boolean shown = open.getOrDefault(active.group(), false);
            if (!shown) {
                pill.setVisible(false);
                return;
            }
            double y = yInLayer(item);
            if (!pill.isVisible()) {
                pill.setVisible(true);
                pill.setLayoutY(0);
                pill.setTranslateY(y);
            } else if (animate) {
                Motion.slideTo(pill, y);
            } else {
                pill.setTranslateY(y);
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
