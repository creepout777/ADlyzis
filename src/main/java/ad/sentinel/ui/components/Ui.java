package ad.sentinel.ui.components;

import ad.sentinel.ui.Motion;
import ad.sentinel.ui.Theme;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.util.Duration;

/** Small helpers the screens are assembled from. */
public final class Ui {

    private Ui() {
    }

    /* ---------------------------------------------------------- text ---- */

    public static Label lbl(String text, String... styleClasses) {
        Label l = new Label(text);
        l.getStyleClass().addAll(styleClasses);
        return l;
    }

    public static Label mono(String text, String... styleClasses) {
        Label l = new Label(text);
        l.getStyleClass().add("mono");
        l.getStyleClass().addAll(styleClasses);
        return l;
    }

    /** 15 px / 700 card title. */
    public static Label cardTitle(String text) {
        return lbl(text, "card-title");
    }

    /** 11 px muted caption. */
    public static Label caption(String text) {
        return lbl(text, "tiny", "t-muted");
    }

    /** 12 px muted body. */
    public static Label small(String text) {
        return lbl(text, "small", "t-muted");
    }

    public static Label bold(String text) {
        return lbl(text, "strong");
    }

    /** Small delta counter ("+3 today"); never shrinks, the label next to it does. */
    public static Label pill(String text) {
        Label l = lbl(text, "pill-counter");
        l.setMinWidth(Region.USE_PREF_SIZE);
        return l;
    }

    public static Label wrapped(String text, double maxWidth, String... styleClasses) {
        Label l = lbl(text, styleClasses);
        l.setWrapText(true);
        l.setMaxWidth(maxWidth);
        /* A wrapped label has a horizontal content bias, so a parent that is short
           on height shrinks it to one line and elides the rest with "...". Asking
           for the preferred height as a minimum keeps every line visible. */
        l.setMinHeight(javafx.scene.layout.Region.USE_PREF_SIZE);
        return l;
    }

    /* -------------------------------------------------------- layout ---- */

    public static HBox row(double gap, Node... children) {
        HBox box = new HBox(gap, children);
        box.setAlignment(Pos.CENTER_LEFT);
        return box;
    }

    public static HBox rowTop(double gap, Node... children) {
        HBox box = new HBox(gap, children);
        box.setAlignment(Pos.TOP_LEFT);
        return box;
    }

    public static VBox col(double gap, Node... children) {
        return new VBox(gap, children);
    }

    /** A horizontal spring. */
    public static Region grow() {
        Region r = new Region();
        HBox.setHgrow(r, Priority.ALWAYS);
        return r;
    }

    public static Region vgrow() {
        Region r = new Region();
        VBox.setVgrow(r, Priority.ALWAYS);
        return r;
    }

    public static Region gap(double width) {
        Region r = new Region();
        r.setMinWidth(width);
        r.setPrefWidth(width);
        r.setMaxWidth(width);
        return r;
    }

    public static Region vgap(double height) {
        Region r = new Region();
        r.setMinHeight(height);
        r.setPrefHeight(height);
        return r;
    }

    /** 1 px divider in the "or" rows of the sign-in card. */
    public static Region hline() {
        Region r = new Region();
        r.getStyleClass().add("divider-line");
        HBox.setHgrow(r, Priority.ALWAYS);
        return r;
    }

    /* ------------------------------------------------------- buttons ---- */

    public static Button primary(String text) {
        Button b = new Button(text);
        b.getStyleClass().add("btn-primary");
        Motion.pressScale(b);
        return b;
    }

    /** The small page-action button used in page headers (12 px / 600). */
    public static Button action(String text) {
        Button b = new Button(text);
        b.getStyleClass().add("btn-action");
        Motion.pressScale(b);
        return b;
    }

    public static Button quiet(String text) {
        Button b = new Button(text);
        b.getStyleClass().add("btn-chip");
        Motion.pressScale(b);
        return b;
    }

    public static Button ghost(String text) {
        Button b = new Button(text);
        b.getStyleClass().add("btn-ghost");
        Motion.pressScale(b);
        return b;
    }

    public static Button iconButton(Node icon, String tooltip) {
        Button b = new Button();
        b.setGraphic(icon);
        b.getStyleClass().add("icon-button");
        b.setTooltip(tip(tooltip));
        b.setAccessibleText(tooltip);
        return b;
    }

    public static Tooltip tip(String text) {
        Tooltip t = new Tooltip(text);
        t.setShowDelay(Duration.millis(350));
        return t;
    }

    /** Primary button with the sliding sheen from the mockups. */
    public static StackPane sheenButton(Button button) {
        Region bar = new Region();
        bar.setPrefWidth(90);
        bar.setMouseTransparent(true);
        bar.setStyle("-fx-background-color: linear-gradient(to right, rgba(255,255,255,0), "
                + "rgba(255,255,255,0.35), rgba(255,255,255,0));");
        StackPane stack = new StackPane(button, bar);
        StackPane.setAlignment(bar, Pos.CENTER_LEFT);
        stack.setMaxWidth(Region.USE_PREF_SIZE);
        bar.maxHeightProperty().bind(button.heightProperty());
        javafx.scene.shape.Rectangle mask = new javafx.scene.shape.Rectangle();
        mask.widthProperty().bind(stack.widthProperty());
        mask.heightProperty().bind(stack.heightProperty());
        mask.setArcWidth(24);
        mask.setArcHeight(24);
        stack.setClip(mask);
        Motion.sheen(stack, bar);
        return stack;
    }

    /* ---------------------------------------------------------- bits ---- */

    public static Label kbd(String text) {
        Label l = new Label(text);
        l.getStyleClass().add("kbd");
        return l;
    }

    public static Circle dot(Color color, double radius) {
        Circle c = new Circle(radius, color);
        return c;
    }

    /** Green "live" dot with the expanding ping ring behind it. */
    public static StackPane liveDot(Color color) {
        Circle ring = new Circle(3.5);
        Circle core = new Circle(3.5, color);
        StackPane stack = new StackPane(ring, core);
        stack.setMinSize(13, 13);
        stack.setPrefSize(13, 13);
        stack.setMaxSize(13, 13);
        Motion.ping(ring, color);
        return stack;
    }

    /** Pill in the top bar: optional leading node plus text. */
    public static HBox statusChip(Node leading, String text, boolean mono) {
        Label label = mono ? mono(text) : new Label(text);
        HBox box = leading == null ? row(7, label) : row(7, leading, label);
        box.getStyleClass().add("status-chip");
        box.setMaxWidth(Region.USE_PREF_SIZE);
        return box;
    }

    /** Key/value row with a hairline on top, as used across every screen. */
    public static HBox specRow(String key, Node value) {
        HBox box = row(12, small(key), grow(), value);
        box.getStyleClass().add("spec-row");
        return box;
    }

    public static HBox specRow(String key, String value) {
        Label v = new Label(value);
        v.getStyleClass().addAll("small", "strong");
        return specRow(key, v);
    }

    public static HBox specRowMono(String key, String value) {
        return specRow(key, mono(value, "small"));
    }

    /** Bold name with a caption under it and a badge on the right. */
    public static HBox statRow(String name, String caption, Node trailing) {
        VBox text = col(0, bold(name));
        if (caption != null) {
            text.getChildren().add(caption(caption));
        }
        HBox row = row(12, text, grow(), trailing);
        row.getStyleClass().add("spec-row");
        return row;
    }

    public static HBox statRow(String name, String caption, String badge, Chip.Tone tone) {
        return statRow(name, caption, Chip.badge(badge, tone));
    }

    /** Title + caption stacked, the standard card heading. */
    public static VBox heading(String title, String caption) {
        VBox box = col(2, cardTitle(title));
        if (caption != null) {
            box.getChildren().add(caption(caption));
        }
        return box;
    }

    /** Card header: heading on the left, trailing node pushed right. */
    public static HBox cardHeader(String title, String caption, Node trailing) {
        HBox box = row(8, heading(title, caption), grow());
        if (trailing != null) {
            box.getChildren().add(trailing);
        }
        return box;
    }

    public static Region colorBlock(Color color, double w, double h, double radius) {
        Region r = new Region();
        r.setMinSize(w, h);
        r.setPrefSize(w, h);
        r.setMaxSize(w, h);
        r.setBackground(new javafx.scene.layout.Background(new javafx.scene.layout.BackgroundFill(
                color, new javafx.scene.layout.CornerRadii(radius), Insets.EMPTY)));
        return r;
    }

    /** Rounded avatar initials bubble used in identity lists. */
    /**
     * The round badge in front of an account. People keep their initials; anything
     * that is not a person (a service account, a machine, a group) shows its AD
     * glyph instead, so a row says what kind of object it is at a glance.
     */
    public static StackPane initials(String text, Color color) {
        return initials(text, color, null);
    }

    public static StackPane initials(String text, Color color, String name) {
        javafx.scene.Node face;
        GraphView.AdKind kind = name == null ? null : GraphView.kindOf(name);
        if (kind != null && kind != GraphView.AdKind.USER && kind != GraphView.AdKind.OBJECT) {
            face = Icons.icon(kind.glyph(), 16, Color.WHITE, 2.0);
        } else {
            Label label = new Label(text);
            label.setStyle("-fx-font-size: 11px; -fx-font-weight: 700; -fx-text-fill: white;");
            face = label;
        }
        StackPane p = new StackPane(face);
        p.setMinSize(30, 30);
        p.setPrefSize(30, 30);
        p.setMaxSize(30, 30);
        p.setBackground(new javafx.scene.layout.Background(new javafx.scene.layout.BackgroundFill(
                color, new javafx.scene.layout.CornerRadii(10), Insets.EMPTY)));
        return p;
    }

    public static Color risk(int score) {
        if (score >= 75) {
            return Theme.RED_DEEP;
        }
        if (score >= 50) {
            return Theme.AMBER_DEEP;
        }
        return Theme.GREEN_TEXT;
    }
}
