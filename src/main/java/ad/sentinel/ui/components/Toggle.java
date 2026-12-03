package ad.sentinel.ui.components;

import ad.sentinel.ui.Motion;
import ad.sentinel.ui.Theme;
import javafx.animation.Interpolator;
import javafx.animation.TranslateTransition;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.effect.DropShadow;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.util.Duration;

/** Pill switch used by the settings rows and the chart option toggles. */
public class Toggle extends StackPane {

    private final BooleanProperty on = new SimpleBooleanProperty(false);

    public Toggle(boolean initial) {
        Rectangle track = new Rectangle(40, 22);
        track.setArcWidth(22);
        track.setArcHeight(22);
        track.setFill(Theme.TRACK);

        javafx.scene.shape.Circle knob = new javafx.scene.shape.Circle(8, Color.WHITE);
        knob.setEffect(new DropShadow(4, 0, 1, Color.rgb(38, 58, 140, 0.35)));

        StackPane.setAlignment(knob, Pos.CENTER_LEFT);
        setAlignment(Pos.CENTER_LEFT);
        setPadding(new javafx.geometry.Insets(0, 0, 0, 3));
        getChildren().addAll(track, knob);
        setMinSize(40, 22);
        setPrefSize(40, 22);
        setMaxSize(40, 22);
        getStyleClass().add("toggle-pill");
        setFocusTraversable(true);
        setAccessibleRole(javafx.scene.AccessibleRole.TOGGLE_BUTTON);

        on.addListener((o, was, now) -> {
            track.setFill(now ? Theme.PRIMARY : Theme.TRACK);
            double to = now ? 18 : 0;
            if (Motion.reduced()) {
                knob.setTranslateX(to);
            } else {
                TranslateTransition t = new TranslateTransition(Duration.millis(160), knob);
                t.setToX(to);
                t.setInterpolator(Interpolator.EASE_OUT);
                t.play();
            }
        });
        on.set(initial);
        knob.setTranslateX(initial ? 18 : 0);
        track.setFill(initial ? Theme.PRIMARY : Theme.TRACK);

        setOnMouseClicked(e -> on.set(!on.get()));
        setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.SPACE || e.getCode() == KeyCode.ENTER) {
                on.set(!on.get());
                e.consume();
            }
        });
    }

    public BooleanProperty onProperty() {
        return on;
    }

    public boolean isOn() {
        return on.get();
    }

    /** Settings row: label, caption and the switch pushed right. */
    public static HBox row(String label, String caption, Toggle toggle) {
        Label name = Ui.lbl(label, "small", "strong");
        HBox box = Ui.row(12, Ui.col(2, name, Ui.caption(caption)), Ui.grow(), toggle);
        box.getStyleClass().add("spec-row");
        return box;
    }

    /** Segmented switch used for chart options ("Model" / "Rules"). */
    public static HBox segmented(String[] options, int selected, java.util.function.IntConsumer onSelect) {
        HBox box = new HBox(4);
        box.getStyleClass().add("segmented");
        box.setAlignment(Pos.CENTER_LEFT);
        for (int i = 0; i < options.length; i++) {
            final int index = i;
            javafx.scene.control.Button button = new javafx.scene.control.Button(options[i]);
            button.getStyleClass().add("segment");
            if (i == selected) {
                button.getStyleClass().add("segment-active");
            }
            button.setOnAction(e -> {
                for (var child : box.getChildren()) {
                    child.getStyleClass().remove("segment-active");
                }
                button.getStyleClass().add("segment-active");
                onSelect.accept(index);
            });
            box.getChildren().add(button);
        }
        return box;
    }
}
