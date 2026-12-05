package ad.sentinel.ui.components;

import ad.sentinel.ui.Motion;
import javafx.animation.FadeTransition;
import javafx.animation.Interpolator;
import javafx.animation.ParallelTransition;
import javafx.animation.ScaleTransition;
import javafx.animation.TranslateTransition;
import javafx.geometry.Bounds;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.geometry.Rectangle2D;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.SnapshotParameters;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.effect.GaussianBlur;
import javafx.scene.image.ImageView;
import javafx.scene.image.WritableImage;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.util.Duration;

/**
 * Frosted-glass popovers and modals drawn inside the window.
 * <p>
 * JavaFX menus and tooltips are separate OS windows, so they cannot blur what is
 * behind them. These popovers live in an overlay on top of the scene instead: when
 * one opens it snapshots the area behind it, blurs that, and lays a translucent
 * white sheet on top, which is the same frosted look as the cards.
 */
public final class GlassPopover {

    private static final double RADIUS = 18;
    private static final double BLUR = 22;

    private final StackPane host;
    private final Pane overlay = new Pane();
    private final StackPane panel = new StackPane();
    private Runnable onClose;
    private boolean closing;

    private GlassPopover(StackPane host) {
        this.host = host;
    }

    /** Opens {@code content} under {@code anchor}, right-aligned with it. */
    public static GlassPopover below(Node anchor, Node content, double width) {
        StackPane host = hostOf(anchor);
        if (host == null) {
            return null;
        }
        GlassPopover pop = new GlassPopover(host);
        pop.build(content, width, false);
        Bounds a = host.sceneToLocal(anchor.localToScene(anchor.getBoundsInLocal()));
        pop.open(h -> {
            double x = Math.max(12, Math.min(a.getMaxX() - width, host.getWidth() - width - 12));
            return new double[]{x, a.getMaxY() + 8};
        }, width, false);
        return pop;
    }

    /** Opens {@code content} under {@code anchor}, left-aligned with it (for the sidebar). */
    public static GlassPopover belowLeft(Node anchor, Node content, double width) {
        StackPane host = hostOf(anchor);
        if (host == null) {
            return null;
        }
        GlassPopover pop = new GlassPopover(host);
        pop.build(content, width, false);
        Bounds a = host.sceneToLocal(anchor.localToScene(anchor.getBoundsInLocal()));
        pop.open(h -> new double[]{Math.max(12, a.getMinX()), a.getMaxY() + 8}, width, false);
        return pop;
    }

    /** Opens {@code content} as a centred modal over a softly dimmed window. */
    public static GlassPopover modal(Node anywhere, Node content, double width) {
        StackPane host = hostOf(anywhere);
        if (host == null) {
            return null;
        }
        GlassPopover pop = new GlassPopover(host);
        pop.build(content, width, true);
        pop.open(h -> new double[]{(host.getWidth() - width) / 2,
                Math.max(24, (host.getHeight() - h) / 2 - 20)}, width, true);
        return pop;
    }

    public GlassPopover onClose(Runnable action) {
        this.onClose = action;
        return this;
    }

    private static StackPane hostOf(Node node) {
        if (node.getScene() == null) {
            return null;
        }
        Parent root = node.getScene().getRoot();
        return root instanceof StackPane stack ? stack : null;
    }

    private void build(Node content, double width, boolean modal) {
        overlay.setPickOnBounds(true);
        overlay.prefWidthProperty().bind(host.widthProperty());
        overlay.prefHeightProperty().bind(host.heightProperty());
        overlay.setStyle(modal ? "-fx-background-color: rgba(30, 40, 90, 0.16);" : "-fx-background-color: transparent;");
        overlay.setOnMouseClicked(e -> {
            if (e.getTarget() == overlay) {
                close();
            }
        });
        overlay.addEventFilter(KeyEvent.KEY_PRESSED, e -> {
            if (e.getCode() == KeyCode.ESCAPE) {
                close();
                e.consume();
            }
        });

        Region sheet = new Region();
        sheet.getStyleClass().add("glass-popover");
        VBox body = new VBox(content);
        body.setPadding(new Insets(8));
        /* wrapped captions are measured before they know their width, which makes a
           row hundreds of pixels tall; pin them to the width they will really get:
           popover - body padding (16) - row padding (20) - icon tile and gap (41) */
        double captionWidth = width - 77;
        for (Node caption : content.lookupAll(".popover-item-caption")) {
            if (caption instanceof Label label && label.isWrapText()) {
                label.setMinWidth(captionWidth);
                label.setPrefWidth(captionWidth);
                label.setMaxWidth(captionWidth);
                label.setMinHeight(Region.USE_PREF_SIZE);
            }
        }
        panel.getChildren().addAll(sheet, body);
        panel.setPrefWidth(width);
        panel.setMinWidth(width);
        panel.setMaxWidth(width);
    }

    private void open(java.util.function.DoubleFunction<double[]> placeFor, double width, boolean modal) {
        /* measure in place, with the real stylesheet, while still invisible */
        overlay.setVisible(false);
        overlay.getChildren().add(panel);
        host.getChildren().add(overlay);
        panel.applyCss();
        double height = panel.prefHeight(width);
        panel.resize(width, height);
        double[] xy = placeFor.apply(height);
        double x = xy[0];
        double y = xy[1];
        panel.setLayoutX(x);
        panel.setLayoutY(y);

        /* frosted backdrop: a blurred copy of exactly what sits behind the panel */
        double pad = BLUR * 1.5;
        Rectangle2D view = new Rectangle2D(x - pad, y - pad, width + 2 * pad, height + 2 * pad);
        SnapshotParameters params = new SnapshotParameters();
        params.setViewport(view);
        params.setFill(Color.web("#EEF1FB"));
        WritableImage behind = host.snapshot(params, null);
        ImageView frost = new ImageView(behind);
        frost.setEffect(new GaussianBlur(BLUR));
        frost.setLayoutX(-pad);
        frost.setLayoutY(-pad);
        frost.setManaged(false);
        Pane frostBox = new Pane(frost);
        Rectangle clip = new Rectangle();
        clip.setArcWidth(RADIUS * 2);
        clip.setArcHeight(RADIUS * 2);
        clip.widthProperty().bind(panel.widthProperty());
        clip.heightProperty().bind(panel.heightProperty());
        frostBox.setClip(clip);
        frostBox.setMouseTransparent(true);
        panel.getChildren().add(0, frostBox);

        overlay.setVisible(true);
        overlay.setFocusTraversable(true);
        overlay.requestFocus();

        if (Motion.reduced()) {
            return;
        }
        overlay.setOpacity(0);
        FadeTransition fade = new FadeTransition(Duration.millis(160), overlay);
        fade.setToValue(1);
        TranslateTransition slide = new TranslateTransition(Duration.millis(200), panel);
        slide.setFromY(modal ? 10 : -6);
        slide.setToY(0);
        slide.setInterpolator(Interpolator.EASE_OUT);
        ScaleTransition scale = new ScaleTransition(Duration.millis(200), panel);
        scale.setFromX(0.97);
        scale.setFromY(0.97);
        scale.setToX(1);
        scale.setToY(1);
        scale.setInterpolator(Interpolator.EASE_OUT);
        new ParallelTransition(fade, slide, scale).play();
    }

    public void close() {
        if (closing) {
            return;
        }
        closing = true;
        Runnable remove = () -> {
            host.getChildren().remove(overlay);
            if (onClose != null) {
                onClose.run();
            }
        };
        if (Motion.reduced()) {
            remove.run();
            return;
        }
        FadeTransition fade = new FadeTransition(Duration.millis(120), overlay);
        fade.setToValue(0);
        fade.setOnFinished(e -> remove.run());
        fade.play();
    }

    /* ------------------------------------------------------------ content helpers */

    /** A clickable row: icon, title, optional caption; closes the popover when used. */
    public static HBox item(String iconPath, String title, String caption, Runnable action,
                            GlassPopover[] owner) {
        VBox text = new VBox(1, Ui.lbl(title, "popover-item-title"));
        if (caption != null) {
            Label sub = Ui.lbl(caption, "popover-item-caption");
            sub.setWrapText(true);
            text.getChildren().add(sub);
        }
        HBox row = new HBox(11);
        row.setAlignment(Pos.CENTER_LEFT);
        if (iconPath != null) {
            StackPane tile = new StackPane(Icons.icon(iconPath, 15, ad.sentinel.ui.Theme.PRIMARY, 1.9));
            tile.getStyleClass().add("popover-icon");
            tile.setMinSize(30, 30);
            tile.setMaxSize(30, 30);
            row.getChildren().add(tile);
        }
        row.getChildren().add(text);
        row.getStyleClass().add("popover-item");
        row.setMaxWidth(Double.MAX_VALUE);
        row.setFocusTraversable(true);
        Runnable fire = () -> {
            if (owner[0] != null) {
                owner[0].close();
            }
            if (action != null) {
                action.run();
            }
        };
        row.setOnMouseClicked(e -> fire.run());
        row.setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.ENTER || e.getCode() == KeyCode.SPACE) {
                fire.run();
            }
        });
        return row;
    }

    /** Small uppercase heading inside a popover. */
    public static Node header(String title, Node trailing) {
        HBox box = new HBox(8, Ui.lbl(title, "popover-header"), Ui.grow());
        if (trailing != null) {
            box.getChildren().add(trailing);
        }
        box.setAlignment(Pos.CENTER_LEFT);
        box.setPadding(new Insets(6, 10, 6, 10));
        return box;
    }

    public static Node divider() {
        Region line = new Region();
        line.getStyleClass().add("popover-divider");
        line.setMinHeight(1);
        line.setMaxHeight(1);
        VBox.setMargin(line, new Insets(4, 8, 4, 8));
        return line;
    }
}
