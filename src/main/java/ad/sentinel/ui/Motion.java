package ad.sentinel.ui;

import javafx.animation.Animation;
import javafx.animation.FadeTransition;
import javafx.animation.Interpolator;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.ParallelTransition;
import javafx.animation.ScaleTransition;
import javafx.animation.Timeline;
import javafx.animation.TranslateTransition;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.DoubleProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.scene.CacheHint;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Region;
import javafx.scene.paint.Color;
import javafx.scene.shape.Arc;
import javafx.scene.shape.Shape;
import javafx.util.Duration;

import java.util.ArrayList;
import java.util.List;
import java.util.function.DoubleFunction;

/**
 * Every animation in the app. A single "Reduce motion" switch makes all of them
 * instant: ambient loops stop and jump to a resting state, one-shot entrances
 * apply their end values straight away.
 */
public final class Motion {

    private Motion() {
    }

    private record Ambient(Animation animation, Runnable rest) {
    }

    private static final BooleanProperty REDUCE = new SimpleBooleanProperty(false);
    private static final List<Ambient> AMBIENT = new ArrayList<>();
    private static boolean windowPaused;

    static {
        REDUCE.addListener((o, was, now) -> {
            if (now) {
                AMBIENT.forEach(a -> {
                    a.animation().stop();
                    a.rest().run();
                });
            } else if (!windowPaused) {
                AMBIENT.forEach(a -> a.animation().play());
            }
        });
    }

    /** Global "Reduce motion" setting, surfaced by the Settings &amp; RBAC screen. */
    public static BooleanProperty reduceMotionProperty() {
        return REDUCE;
    }

    public static boolean reduced() {
        return REDUCE.get();
    }

    /** Pauses or resumes every ambient loop, e.g. while the window is minimized. */
    public static void setWindowPaused(boolean paused) {
        windowPaused = paused;
        if (paused) {
            AMBIENT.forEach(a -> a.animation().pause());
        } else if (!reduced()) {
            AMBIENT.forEach(a -> a.animation().play());
        }
    }

    private static void ambient(Animation animation, Runnable rest) {
        AMBIENT.add(new Ambient(animation, rest));
        if (reduced()) {
            rest.run();
        } else if (!windowPaused) {
            animation.play();
        }
    }

    /**
     * Vector nodes are left uncached so every frame is re-drawn at its true size.
     * Caching them and transforming the bitmap (the old {@code CacheHint.SPEED})
     * is cheaper, but the stored image is stretched rather than redrawn, which is
     * exactly what made scaled nodes look pixelated while they moved.
     */
    private static void crisp(Node node) {
        node.setCache(false);
    }

    /**
     * Plays an animation with the node's bitmap cache switched off, then switches it
     * back on. Every card carries a 32 px drop shadow, so leaving the cache on at
     * rest means that blur is computed once rather than on every frame the drifting
     * background repaints; switching it off for the duration of a move means the
     * card is re-drawn at its true size rather than stretched, so the text stays
     * sharp. This is what keeps the motion both smooth and crisp.
     */
    public static void playCrisp(Node node, Animation animation) {
        boolean cached = node.isCache();
        node.setCache(false);
        animation.setOnFinished(e -> {
            if (cached) {
                node.setCacheHint(CacheHint.QUALITY);
                node.setCache(true);
            }
        });
        animation.play();
    }

    /* ================================================================== */
    /*  Ambient                                                            */
    /* ================================================================== */

    /** Background blob: slow drift plus a gentle scale, auto-reversing forever. */
    public static void drift(Node blob, double dx, double dy, double fromScale, double toScale, double seconds) {
        TranslateTransition move = new TranslateTransition(Duration.seconds(seconds), blob);
        move.setByX(dx);
        move.setByY(dy);
        move.setInterpolator(Interpolator.EASE_BOTH);
        move.setAutoReverse(true);
        move.setCycleCount(Animation.INDEFINITE);

        /* The blobs stay cached, so they must not be scaled: a scaled cache is a
           stretched bitmap. They breathe on opacity instead, which a cached node
           applies without re-sampling a single pixel. */
        double rest = blob.getOpacity();
        FadeTransition breathe = new FadeTransition(Duration.seconds(seconds), blob);
        breathe.setFromValue(rest * Math.min(1, fromScale));
        breathe.setToValue(rest * Math.min(1, toScale / fromScale));
        breathe.setInterpolator(Interpolator.EASE_BOTH);
        breathe.setAutoReverse(true);
        breathe.setCycleCount(Animation.INDEFINITE);

        ParallelTransition both = new ParallelTransition(move, breathe);
        ambient(both, () -> {
            blob.setTranslateX(0);
            blob.setTranslateY(0);
            blob.setOpacity(rest);
        });
    }

    /**
     * The pinging ring behind a "live" dot: grows to 9 px and fades out. Driven by
     * scale rather than radius, because a radius change invalidates the layout of
     * the parent on every frame while a scale change does not.
     */
    public static void ping(javafx.scene.shape.Circle ring, Color tone) {
        ring.setFill(Color.TRANSPARENT);
        ring.setStroke(tone);
        ring.setStrokeWidth(2.5);
        ring.setMouseTransparent(true);
        Timeline t = new Timeline(
                new KeyFrame(Duration.ZERO,
                        new KeyValue(ring.scaleXProperty(), 1.0),
                        new KeyValue(ring.scaleYProperty(), 1.0),
                        new KeyValue(ring.opacityProperty(), 0.55)),
                new KeyFrame(Duration.seconds(1.8),
                        new KeyValue(ring.scaleXProperty(), 3.6, Interpolator.EASE_OUT),
                        new KeyValue(ring.scaleYProperty(), 3.6, Interpolator.EASE_OUT),
                        new KeyValue(ring.opacityProperty(), 0.0, Interpolator.EASE_OUT)));
        t.setCycleCount(Animation.INDEFINITE);
        ambient(t, () -> ring.setOpacity(0));
    }

    /**
     * Reveals a node left to right by animating a clip, which costs one repaint
     * per frame and no layout pass. Used by every bar in the app.
     */
    public static void revealWidth(javafx.scene.Node node, double width, double height,
                                  double seconds, double delaySeconds) {
        javafx.scene.shape.Rectangle clip = new javafx.scene.shape.Rectangle(0, 0, width, height);
        node.setClip(clip);
        if (reduced()) {
            clip.setWidth(width);
            return;
        }
        Timeline t = new Timeline(
                new KeyFrame(Duration.ZERO, new KeyValue(clip.widthProperty(), 0.0)),
                new KeyFrame(Duration.seconds(seconds),
                        new KeyValue(clip.widthProperty(), width, Interpolator.EASE_OUT)));
        t.setDelay(Duration.seconds(delaySeconds));
        t.play();
    }

    /** Same idea, growing from the bottom edge: for vertical bar charts. */
    public static void revealUp(javafx.scene.Node node, double width, double height,
                                double seconds, double delaySeconds) {
        javafx.scene.shape.Rectangle clip = new javafx.scene.shape.Rectangle(0, height, width, 0);
        node.setClip(clip);
        if (reduced()) {
            clip.setY(0);
            clip.setHeight(height);
            return;
        }
        Timeline t = new Timeline(
                new KeyFrame(Duration.ZERO,
                        new KeyValue(clip.yProperty(), height),
                        new KeyValue(clip.heightProperty(), 0.0)),
                new KeyFrame(Duration.seconds(seconds),
                        new KeyValue(clip.yProperty(), 0.0, Interpolator.EASE_OUT),
                        new KeyValue(clip.heightProperty(), height, Interpolator.EASE_OUT)));
        t.setDelay(Duration.seconds(delaySeconds));
        t.play();
    }

    /** Clip reveal for a node whose width is only known once it is laid out. */
    public static void revealWidthLater(javafx.scene.layout.Region node, double ratio,
                                        double seconds, double delaySeconds) {
        javafx.scene.shape.Rectangle clip = new javafx.scene.shape.Rectangle();
        clip.heightProperty().bind(node.heightProperty());
        node.setClip(clip);
        javafx.beans.property.DoubleProperty progress =
                new javafx.beans.property.SimpleDoubleProperty(reduced() ? ratio : 0);
        clip.widthProperty().bind(node.widthProperty().multiply(progress));
        if (reduced()) {
            return;
        }
        Timeline t = new Timeline(
                new KeyFrame(Duration.ZERO, new KeyValue(progress, 0.0)),
                new KeyFrame(Duration.seconds(seconds),
                        new KeyValue(progress, ratio, Interpolator.EASE_OUT)));
        t.setDelay(Duration.seconds(delaySeconds));
        t.play();
    }

    /** Blinking stream label: opacity 1 &harr; 0.35 every 1.2 s. */
    public static Animation blink(Node node) {
        FadeTransition f = new FadeTransition(Duration.seconds(0.6), node);
        f.setFromValue(1.0);
        f.setToValue(0.35);
        f.setAutoReverse(true);
        f.setCycleCount(Animation.INDEFINITE);
        ambient(f, () -> node.setOpacity(1));
        return f;
    }

    /** Stops one ambient loop for good, e.g. a status line that has finished. */
    public static void stopAmbient(Animation animation) {
        if (animation == null) {
            return;
        }
        animation.stop();
        AMBIENT.removeIf(a -> a.animation() == animation);
    }

    /** Pulsing halo behind a key graph node. */
    public static void halo(Node node, double seconds) {
        crisp(node);
        Timeline t = new Timeline(
                new KeyFrame(Duration.ZERO,
                        new KeyValue(node.scaleXProperty(), 0.92),
                        new KeyValue(node.scaleYProperty(), 0.92),
                        new KeyValue(node.opacityProperty(), 0.35)),
                new KeyFrame(Duration.seconds(seconds / 2),
                        new KeyValue(node.scaleXProperty(), 1.12, Interpolator.EASE_BOTH),
                        new KeyValue(node.scaleYProperty(), 1.12, Interpolator.EASE_BOTH),
                        new KeyValue(node.opacityProperty(), 0.9, Interpolator.EASE_BOTH)),
                new KeyFrame(Duration.seconds(seconds),
                        new KeyValue(node.scaleXProperty(), 0.92, Interpolator.EASE_BOTH),
                        new KeyValue(node.scaleYProperty(), 0.92, Interpolator.EASE_BOTH),
                        new KeyValue(node.opacityProperty(), 0.35, Interpolator.EASE_BOTH)));
        t.setCycleCount(Animation.INDEFINITE);
        ambient(t, () -> {
            node.setScaleX(1);
            node.setScaleY(1);
            node.setOpacity(0.5);
        });
    }

    /** Observed activity: red dashed stroke flowing along the path. */
    public static void flowObserved(Shape shape) {
        shape.getStrokeDashArray().setAll(10.0, 4.0);
        dashFlow(shape, 56, 1.6);
    }

    /** Theoretical (permission-only) path: amber dashed, slower. */
    public static void flowTheoretical(Shape shape) {
        shape.getStrokeDashArray().setAll(6.0, 8.0);
        dashFlow(shape, 56, 3.2);
    }

    private static void dashFlow(Shape shape, double distance, double seconds) {
        Timeline t = new Timeline(
                new KeyFrame(Duration.ZERO, new KeyValue(shape.strokeDashOffsetProperty(), 0.0)),
                new KeyFrame(Duration.seconds(seconds),
                        new KeyValue(shape.strokeDashOffsetProperty(), -distance, Interpolator.LINEAR)));
        t.setCycleCount(Animation.INDEFINITE);
        ambient(t, () -> shape.setStrokeDashOffset(0));
    }

    /** Light bar sliding across a primary button every 4.5 s. */
    public static void sheen(Region host, Region bar) {
        bar.setMouseTransparent(true);
        Timeline t = new Timeline(
                new KeyFrame(Duration.ZERO, new KeyValue(bar.translateXProperty(), -120.0),
                        new KeyValue(bar.opacityProperty(), 0.0)),
                new KeyFrame(Duration.seconds(0.3), new KeyValue(bar.opacityProperty(), 1.0)),
                new KeyFrame(Duration.seconds(2.0),
                        new KeyValue(bar.translateXProperty(), 420.0, Interpolator.EASE_BOTH),
                        new KeyValue(bar.opacityProperty(), 1.0)),
                new KeyFrame(Duration.seconds(2.4), new KeyValue(bar.opacityProperty(), 0.0)),
                new KeyFrame(Duration.seconds(4.5), new KeyValue(bar.translateXProperty(), 420.0)));
        t.setCycleCount(Animation.INDEFINITE);
        host.widthProperty().addListener((o, a, b) -> bar.setPrefWidth(Math.max(40, b.doubleValue() * 0.4)));
        ambient(t, () -> bar.setOpacity(0));
    }

    /** Loading-screen halo: scale 1 &harr; 1.15 over 2.8 s. */
    public static void breathe(Node node) {
        Timeline t = new Timeline(
                new KeyFrame(Duration.ZERO,
                        new KeyValue(node.scaleXProperty(), 1.0),
                        new KeyValue(node.scaleYProperty(), 1.0),
                        new KeyValue(node.opacityProperty(), 0.55)),
                new KeyFrame(Duration.seconds(1.4),
                        new KeyValue(node.scaleXProperty(), 1.15, Interpolator.EASE_BOTH),
                        new KeyValue(node.scaleYProperty(), 1.15, Interpolator.EASE_BOTH),
                        new KeyValue(node.opacityProperty(), 1.0, Interpolator.EASE_BOTH)),
                new KeyFrame(Duration.seconds(2.8),
                        new KeyValue(node.scaleXProperty(), 1.0, Interpolator.EASE_BOTH),
                        new KeyValue(node.scaleYProperty(), 1.0, Interpolator.EASE_BOTH),
                        new KeyValue(node.opacityProperty(), 0.55, Interpolator.EASE_BOTH)));
        t.setCycleCount(Animation.INDEFINITE);
        ambient(t, () -> node.setOpacity(0.7));
    }

    /** Slow rotation, for the scanning rings on the AD Universe screen. */
    public static void spin(Node node, double seconds) {
        Timeline t = new Timeline(
                new KeyFrame(Duration.ZERO, new KeyValue(node.rotateProperty(), 0.0)),
                new KeyFrame(Duration.seconds(seconds),
                        new KeyValue(node.rotateProperty(), 360.0, Interpolator.LINEAR)));
        t.setCycleCount(Animation.INDEFINITE);
        ambient(t, () -> node.setRotate(0));
    }

    /* ================================================================== */
    /*  Screen enter                                                       */
    /* ================================================================== */

    /** Card entrance: fade 0 &rarr; 1 and rise 12 px, staggered 50 ms, capped at 0.7 s. */
    public static void enter(Node node, int index) {
        double delay = Math.min(index * 0.05, 0.7);
        if (reduced()) {
            node.setOpacity(1);
            node.setTranslateY(0);
            return;
        }
        node.setOpacity(0);
        node.setTranslateY(12);
        FadeTransition fade = new FadeTransition(Duration.millis(450), node);
        fade.setFromValue(0);
        fade.setToValue(1);
        TranslateTransition rise = new TranslateTransition(Duration.millis(450), node);
        rise.setFromY(12);
        rise.setToY(0);
        ParallelTransition both = new ParallelTransition(fade, rise);
        both.setInterpolator(Interpolator.EASE_OUT);
        both.setDelay(Duration.seconds(delay));
        playCrisp(node, both);
    }

    /** Runs {@link #enter} over every managed child of a container, in order. */
    public static void enterChildren(Pane container, int startIndex) {
        int i = startIndex;
        for (Node child : container.getChildren()) {
            if (child.isManaged()) {
                enter(child, i++);
            }
        }
    }

    /** Line / area chart draw-in: dash offset animates from the path length to 0. */
    public static void drawIn(Shape shape, double length, double seconds, double delaySeconds) {
        if (reduced() || length <= 0) {
            shape.getStrokeDashArray().clear();
            shape.setStrokeDashOffset(0);
            return;
        }
        shape.getStrokeDashArray().setAll(length, length);
        shape.setStrokeDashOffset(length);
        Timeline t = new Timeline(
                new KeyFrame(Duration.ZERO, new KeyValue(shape.strokeDashOffsetProperty(), length)),
                new KeyFrame(Duration.seconds(seconds),
                        new KeyValue(shape.strokeDashOffsetProperty(), 0.0, Interpolator.EASE_OUT)));
        t.setDelay(Duration.seconds(delaySeconds));
        t.play();
    }

    /** Fades a node in (area fills, chart labels). */
    public static void fadeIn(Node node, double seconds, double delaySeconds) {
        if (reduced()) {
            node.setOpacity(1);
            return;
        }
        node.setOpacity(0);
        FadeTransition f = new FadeTransition(Duration.seconds(seconds), node);
        f.setFromValue(0);
        f.setToValue(1);
        f.setDelay(Duration.seconds(delaySeconds));
        f.setInterpolator(Interpolator.EASE_OUT);
        f.play();
    }

    /** Donut sweep: the arc grows from 0 to its value in 1.4 s. */
    public static void sweep(Arc arc, double targetLength, double delaySeconds) {
        if (reduced()) {
            arc.setLength(targetLength);
            return;
        }
        arc.setLength(0);
        Timeline t = new Timeline(
                new KeyFrame(Duration.ZERO, new KeyValue(arc.lengthProperty(), 0.0)),
                new KeyFrame(Duration.seconds(1.4),
                        new KeyValue(arc.lengthProperty(), targetLength, Interpolator.EASE_OUT)));
        t.setDelay(Duration.seconds(delaySeconds));
        t.play();
    }

    /** Grows a bar to its width, used by score bars and bar charts. */
    public static void grow(Region bar, double targetWidth, double delaySeconds) {
        if (reduced()) {
            bar.setPrefWidth(targetWidth);
            return;
        }
        bar.setPrefWidth(0);
        DoubleProperty w = new SimpleDoubleProperty(0);
        w.addListener((o, a, b) -> bar.setPrefWidth(b.doubleValue()));
        Timeline t = new Timeline(
                new KeyFrame(Duration.ZERO, new KeyValue(w, 0.0)),
                new KeyFrame(Duration.seconds(1.0), new KeyValue(w, targetWidth, Interpolator.EASE_OUT)));
        t.setDelay(Duration.seconds(delaySeconds));
        t.play();
    }

    /** KPI numbers count up from 0 in 800 ms. */
    public static void countUp(Label label, double target, DoubleFunction<String> format, double delaySeconds) {
        if (reduced()) {
            label.setText(format.apply(target));
            return;
        }
        DoubleProperty value = new SimpleDoubleProperty(0);
        value.addListener((o, a, b) -> label.setText(format.apply(b.doubleValue())));
        label.setText(format.apply(0));
        Timeline t = new Timeline(
                new KeyFrame(Duration.ZERO, new KeyValue(value, 0.0)),
                new KeyFrame(Duration.millis(800), new KeyValue(value, target, Interpolator.EASE_OUT)));
        t.setDelay(Duration.seconds(delaySeconds));
        t.play();
    }

    /* ================================================================== */
    /*  Page switching                                                     */
    /* ================================================================== */

    /** Outgoing page: fade out and move up 8 px in 140 ms, then run {@code after}. */
    public static void pageOut(Node node, Runnable after) {
        if (reduced()) {
            after.run();
            return;
        }
        FadeTransition fade = new FadeTransition(Duration.millis(140), node);
        fade.setFromValue(node.getOpacity());
        fade.setToValue(0);
        TranslateTransition up = new TranslateTransition(Duration.millis(140), node);
        up.setToY(-8);
        ParallelTransition both = new ParallelTransition(fade, up);
        both.setInterpolator(Interpolator.EASE_IN);
        both.setOnFinished(e -> after.run());
        both.play();
    }

    /** Incoming page: fade in and rise 16 px in 260 ms. */
    public static void pageIn(Node node, Runnable afterwards) {
        if (reduced()) {
            node.setOpacity(1);
            node.setTranslateY(0);
            afterwards.run();
            return;
        }
        node.setOpacity(0);
        node.setTranslateY(16);
        FadeTransition fade = new FadeTransition(Duration.millis(260), node);
        fade.setFromValue(0);
        fade.setToValue(1);
        TranslateTransition rise = new TranslateTransition(Duration.millis(260), node);
        rise.setFromY(16);
        rise.setToY(0);
        ParallelTransition both = new ParallelTransition(fade, rise);
        both.setInterpolator(Interpolator.EASE_OUT);
        both.setOnFinished(e -> afterwards.run());
        both.play();
    }

    /** Slides the sidebar's active pill to a new vertical position in 220 ms. */
    public static void slideTo(Node pill, double toY) {
        if (reduced()) {
            pill.setTranslateY(toY);
            return;
        }
        TranslateTransition t = new TranslateTransition(Duration.millis(220), pill);
        t.setToY(toY);
        t.setInterpolator(Interpolator.EASE_OUT);
        t.play();
    }

    /** Top-bar title cross-fade: 120 ms out, swap, 160 ms in. */
    public static void crossFade(Node node, Runnable swap) {
        if (reduced()) {
            swap.run();
            node.setOpacity(1);
            return;
        }
        FadeTransition out = new FadeTransition(Duration.millis(120), node);
        out.setFromValue(1);
        out.setToValue(0);
        out.setOnFinished(e -> {
            swap.run();
            FadeTransition in = new FadeTransition(Duration.millis(160), node);
            in.setFromValue(0);
            in.setToValue(1);
            in.play();
        });
        out.play();
    }

    /** Details panel sliding in from the right: 24 px plus a fade, 220 ms. */
    public static void slideInFromRight(Node node) {
        if (reduced()) {
            node.setOpacity(1);
            node.setTranslateX(0);
            return;
        }
        node.setOpacity(0);
        node.setTranslateX(24);
        FadeTransition fade = new FadeTransition(Duration.millis(220), node);
        fade.setFromValue(0);
        fade.setToValue(1);
        TranslateTransition slide = new TranslateTransition(Duration.millis(220), node);
        slide.setFromX(24);
        slide.setToX(0);
        ParallelTransition both = new ParallelTransition(fade, slide);
        both.setInterpolator(Interpolator.EASE_OUT);
        both.play();
    }

    /** Sign-in &rarr; loading: the form scales to 0.97 and fades in 220 ms. */
    public static void signInExit(Node form, Node panel, Runnable after) {
        if (reduced()) {
            after.run();
            return;
        }
        ScaleTransition shrink = new ScaleTransition(Duration.millis(220), form);
        shrink.setToX(0.97);
        shrink.setToY(0.97);
        FadeTransition formFade = new FadeTransition(Duration.millis(220), form);
        formFade.setToValue(0);
        TranslateTransition panelSlide = new TranslateTransition(Duration.millis(220), panel);
        panelSlide.setByX(24);
        FadeTransition panelFade = new FadeTransition(Duration.millis(220), panel);
        panelFade.setToValue(0);
        ParallelTransition all = new ParallelTransition(shrink, formFade, panelSlide, panelFade);
        all.setInterpolator(Interpolator.EASE_IN);
        all.setOnFinished(e -> after.run());
        all.play();
    }

    /** Fades a whole screen out (loading &rarr; Command Center). */
    public static void fadeOut(Node node, double millis, Runnable after) {
        if (reduced()) {
            after.run();
            return;
        }
        FadeTransition f = new FadeTransition(Duration.millis(millis), node);
        f.setFromValue(node.getOpacity());
        f.setToValue(0);
        f.setOnFinished(e -> after.run());
        f.play();
    }

    /* ================================================================== */
    /*  Hover and press                                                    */
    /* ================================================================== */

    /** Cards lift 2 px and their shadow deepens, 150 ms. */
    public static void hoverLift(Region card) {
        DropShadow rest = new DropShadow(32, 0, 12, Color.rgb(60, 80, 160, 0.10));
        DropShadow hover = new DropShadow(44, 0, 18, Color.rgb(60, 80, 160, 0.20));
        card.setOnMouseEntered(e -> {
            card.setEffect(hover);
            if (reduced()) {
                card.setTranslateY(-2);
            } else {
                TranslateTransition t = new TranslateTransition(Duration.millis(150), card);
                t.setToY(-2);
                t.setInterpolator(Interpolator.EASE_OUT);
                playCrisp(card, t);
            }
        });
        card.setOnMouseExited(e -> {
            card.setEffect(rest);
            if (reduced()) {
                card.setTranslateY(0);
            } else {
                TranslateTransition t = new TranslateTransition(Duration.millis(150), card);
                t.setToY(0);
                t.setInterpolator(Interpolator.EASE_OUT);
                playCrisp(card, t);
            }
        });
    }

    /** Buttons scale to 0.98 while pressed. */
    public static void pressScale(Region button) {
        button.setOnMousePressed(e -> {
            if (!reduced()) {
                ScaleTransition t = new ScaleTransition(Duration.millis(90), button);
                t.setToX(0.98);
                t.setToY(0.98);
                t.play();
            }
        });
        button.setOnMouseReleased(e -> {
            if (!reduced()) {
                ScaleTransition t = new ScaleTransition(Duration.millis(120), button);
                t.setToX(1);
                t.setToY(1);
                t.play();
            }
        });
    }
}
