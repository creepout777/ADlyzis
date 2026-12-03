package ad.sentinel.ui.screens;

import ad.sentinel.service.mock.Lab;
import ad.sentinel.ui.Motion;
import ad.sentinel.ui.Theme;
import ad.sentinel.ui.components.Logo;
import ad.sentinel.ui.components.Ui;
import ad.sentinel.ui.shell.FrostBackground;
import javafx.animation.Interpolator;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.PauseTransition;
import javafx.animation.Timeline;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Hyperlink;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundFill;
import javafx.scene.layout.CornerRadii;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.RadialGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.Circle;
import javafx.util.Duration;

import java.util.List;

/**
 * Loading screen, from {@code mockups/Splash.dc.html}: the logo tile breathes, the
 * progress bar fills in 2.4 s and the three status lines tick green one by one.
 */
public class LoadingScreen extends StackPane {

    public LoadingScreen(Runnable onDone) {
        FrostBackground background = new FrostBackground();
        background.prefWidthProperty().bind(widthProperty());
        background.prefHeightProperty().bind(heightProperty());

        Circle halo = new Circle(90);
        halo.setFill(new RadialGradient(0, 0, 0.5, 0.5, 0.5, true, CycleMethod.NO_CYCLE,
                new Stop(0, Color.rgb(47, 91, 234, 0.28)),
                new Stop(0.7, Color.rgb(122, 90, 248, 0))));
        Motion.breathe(halo);
        StackPane mark = new StackPane(halo, Logo.tile(120, 78));
        mark.setMinSize(180, 180);
        mark.setPrefSize(180, 180);
        mark.setMaxSize(180, 180);

        javafx.scene.control.Label wordmark = Ui.lbl("Sentinel", "splash-wordmark");

        Region fill = new Region();
        fill.setBackground(new Background(new BackgroundFill(
                new javafx.scene.paint.LinearGradient(0, 0, 1, 0, true, CycleMethod.NO_CYCLE,
                        new Stop(0, Theme.BRAND_BLUE), new Stop(1, Theme.BRAND_VIOLET)),
                new CornerRadii(3), Insets.EMPTY)));
        fill.setPrefSize(320, 6);
        fill.setMinSize(320, 6);
        fill.setMaxSize(320, 6);
        StackPane track = new StackPane(fill);
        StackPane.setAlignment(fill, Pos.CENTER_LEFT);
        track.getStyleClass().add("progress-track");
        track.setMinHeight(8);
        track.setPrefHeight(8);
        track.setMaxHeight(8);
        track.setPrefWidth(320);
        track.setMaxWidth(320);
        track.setAccessibleText("Loading");

        List<StepLine> steps = List.of(
                new StepLine("Signed in as LAB\\soc.analyst"),
                new StepLine("Connected to Wazuh manager"),
                new StepLine("Loading AD graph · " + Lab.DOMAIN + " · " + Lab.AD_OBJECTS + " objects"));
        VBox stepList = new VBox(6);
        steps.forEach(step -> stepList.getChildren().add(step.node()));

        Hyperlink skip = new Hyperlink("Skip to Command Center →");
        skip.getStyleClass().add("link");

        /* A VBox fills its children to the content width by default, and this one is
           stretched across the window by the StackPane, so a plain column of the bar
           and the step lines ends up pinned to the left edge. Both the block and the
           column that holds it are pinned to their own width instead. */
        stepList.setAlignment(Pos.CENTER_LEFT);
        VBox progressBlock = Ui.col(12, track, stepList);
        progressBlock.setAlignment(Pos.CENTER);
        progressBlock.setMaxWidth(Region.USE_PREF_SIZE);

        VBox stack = new VBox(26, mark, wordmark, progressBlock, skip);
        stack.setAlignment(Pos.CENTER);
        stack.setMaxWidth(Region.USE_PREF_SIZE);
        getChildren().addAll(background, stack);
        StackPane.setAlignment(stack, Pos.CENTER);

        Runnable finish = () -> Motion.fadeOut(this, 300, onDone);
        skip.setOnAction(e -> finish.run());

        if (Motion.reduced()) {
            steps.forEach(StepLine::markDone);
            PauseTransition hold = new PauseTransition(Duration.millis(500));
            hold.setOnFinished(e -> finish.run());
            hold.play();
            return;
        }

        /* the bar is revealed through a clip, so filling it costs no layout pass */
        javafx.scene.shape.Rectangle reveal = new javafx.scene.shape.Rectangle(0, 0, 0, 6);
        fill.setClip(reveal);
        Timeline progress = new Timeline(
                new KeyFrame(Duration.ZERO, new KeyValue(reveal.widthProperty(), 12.0)),
                new KeyFrame(Duration.seconds(2.4),
                        new KeyValue(reveal.widthProperty(), 320.0, Interpolator.EASE_BOTH)));
        progress.setOnFinished(e -> finish.run());
        progress.play();

        for (int i = 0; i < steps.size(); i++) {
            StepLine step = steps.get(i);
            PauseTransition tick = new PauseTransition(Duration.seconds(0.5 + i * 0.7));
            tick.setOnFinished(e -> step.markDone());
            tick.play();
        }
    }

    /** One status line: a grey dot that turns green, or blinks while in progress. */
    private static final class StepLine {
        private final Circle dot = new Circle(4, Theme.PRIMARY);
        private final HBox node;
        private final javafx.animation.Animation pulse;

        StepLine(String text) {
            node = Ui.row(8, dot, Ui.lbl(text, "splash-step"));
            pulse = Motion.blink(dot);
        }

        HBox node() {
            return node;
        }

        void markDone() {
            Motion.stopAmbient(pulse);
            dot.setFill(Theme.GREEN);
            dot.setOpacity(1);
        }
    }
}
