package ad.sentinel.ui.components;

import ad.sentinel.ui.Motion;
import ad.sentinel.ui.Theme;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundFill;
import javafx.scene.layout.CornerRadii;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;

/** Risk / coverage bar: a grey track with a coloured fill that grows on enter. */
public final class ScoreBar {

    private ScoreBar() {
    }

    /** Fixed-width bar, e.g. the 120 px risk bars in identity lists. */
    public static StackPane of(double percent, double width, double height, Color color) {
        double filled = Math.max(0, Math.min(1, percent / 100.0)) * width;
        Region track = block(Theme.TRACK, width, height);
        Region fill = block(color, filled, height);
        fill.setMinWidth(filled);
        fill.setMaxWidth(filled);
        StackPane stack = new StackPane(track, fill);
        StackPane.setAlignment(fill, Pos.CENTER_LEFT);
        stack.setMinSize(width, height);
        stack.setPrefSize(width, height);
        stack.setMaxSize(width, height);
        Motion.revealWidth(fill, filled, height, 1.0, 0.3);
        return stack;
    }

    /** Bar that fills the width it is given. */
    public static StackPane flexible(double percent, double height, Color color) {
        Region track = block(Theme.TRACK, 0, height);
        Region fill = block(color, 0, height);
        StackPane stack = new StackPane(track, fill);
        StackPane.setAlignment(fill, Pos.CENTER_LEFT);
        stack.setMinHeight(height);
        stack.setPrefHeight(height);
        stack.setMaxHeight(height);
        track.prefWidthProperty().bind(stack.widthProperty());
        double ratio = Math.max(0, Math.min(1, percent / 100.0));
        fill.prefWidthProperty().bind(stack.widthProperty());
        Motion.revealWidthLater(fill, ratio, 1.0, 0.3);
        return stack;
    }

    /** Bar with the value printed on the right, the common identity-row shape. */
    public static HBox withValue(int score, double barWidth, Color color) {
        var value = Ui.lbl(String.valueOf(score), "score-label");
        value.setTextFill(color);
        /* the number is never allowed to shrink to an ellipsis; the bar gives way instead */
        value.setMinWidth(javafx.scene.layout.Region.USE_PREF_SIZE);
        var bar = of(score, barWidth, 6, color);
        HBox.setHgrow(bar, javafx.scene.layout.Priority.SOMETIMES);
        bar.setMinWidth(20);
        HBox box = new HBox(8, bar, value);
        box.setAlignment(Pos.CENTER_LEFT);
        return box;
    }

    private static Region block(Color color, double width, double height) {
        Region r = new Region();
        r.setMinHeight(height);
        r.setPrefHeight(height);
        r.setMaxHeight(height);
        r.setPrefWidth(width);
        r.setBackground(new Background(new BackgroundFill(color, new CornerRadii(height / 2), Insets.EMPTY)));
        return r;
    }
}
