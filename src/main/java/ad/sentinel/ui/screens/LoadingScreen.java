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

        /* one status line that changes, instead of a stack of three */
        String[] messages = {"Signing in as LAB\soc.analyst",
                "Connecting to Wazuh manager",
                "Loading AD graph · " + Lab.DOMAIN + " · " + Lab.AD_OBJECTS + " objects"};
        javafx.scene.control.Label status = Ui.lbl(messages[0], "small", "t-muted");

        Hyperlink skip = new Hyperlink("Skip to Command Center →");
        skip.getStyleClass().add("link");

        /* A VBox fills its children to the content width by default, and this one is
           stretched across the window by the StackPane, so a plain column of the bar
           and the step lines ends up pinned to the left edge. Both the block and the
           column that holds it are pinned to their own width instead. */
        VBox progressBlock = Ui.col(12, track, status);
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
            status.setText(messages[messages.length - 1]);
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

        for (int i = 1; i < messages.length; i++) {
            String message = messages[i];
            PauseTransition tick = new PauseTransition(Duration.seconds(0.8 * i));
            tick.setOnFinished(e -> status.setText(message));
            tick.play();
        }
    }
}
