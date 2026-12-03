package ad.sentinel.ui.components;

import ad.sentinel.ui.Theme;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Line;

import java.util.List;

/** Vertical step timeline and horizontal swimlanes for the story / forensic screens. */
public final class TimelineView {

    private TimelineView() {
    }

    public record Step(String time, String tag, String label, String detail, Color color) {
    }

    /** Vertical timeline: time, dot on a rail, MITRE tag and label. */
    public static VBox vertical(List<Step> steps) {
        VBox box = new VBox(0);
        for (int i = 0; i < steps.size(); i++) {
            Step step = steps.get(i);
            boolean last = i == steps.size() - 1;

            VBox rail = new VBox();
            rail.setAlignment(Pos.TOP_CENTER);
            rail.setMinWidth(18);
            Circle dot = new Circle(5, step.color());
            dot.setStroke(Color.WHITE);
            dot.setStrokeWidth(2);
            rail.getChildren().add(dot);
            if (!last) {
                Region line = new Region();
                line.setMinWidth(2);
                line.setPrefWidth(2);
                line.setMinHeight(26);
                VBox.setVgrow(line, Priority.ALWAYS);
                line.setStyle("-fx-background-color: " + hex(Theme.ROW_LINE) + ";");
                rail.getChildren().add(line);
            }

            VBox text = new VBox(2);
            HBox top = Ui.row(8, Ui.mono(step.time(), "small", "strong"));
            if (step.tag() != null) {
                top.getChildren().add(Chip.of(step.tag(), Chip.Tone.VIOLET));
            }
            text.getChildren().add(top);
            text.getChildren().add(Ui.lbl(step.label(), "small"));
            if (step.detail() != null) {
                text.getChildren().add(Ui.caption(step.detail()));
            }
            VBox.setMargin(text, new javafx.geometry.Insets(0, 0, last ? 0 : 14, 0));

            HBox row = Ui.rowTop(10, rail, text);
            box.getChildren().add(row);
        }
        return box;
    }

    /** Horizontal step strip: dots joined by a rail with the time under each dot. */
    public static Node horizontal(List<Step> steps, double height) {
        HBox lane = new HBox();
        lane.setAlignment(Pos.CENTER);
        lane.setMinHeight(height);
        for (int i = 0; i < steps.size(); i++) {
            Step step = steps.get(i);
            VBox column = new VBox(6);
            column.setAlignment(Pos.CENTER);
            Circle dot = new Circle(7, step.color());
            StackPane dotWrap = new StackPane(dot);
            column.getChildren().addAll(
                    Ui.mono(step.time(), "tiny", "strong"),
                    dotWrap,
                    Ui.lbl(step.tag() == null ? "" : step.tag(), "tiny", "t-muted"),
                    Ui.wrapped(step.label(), 150, "tiny"));
            column.setMaxWidth(160);
            lane.getChildren().add(column);
            if (i < steps.size() - 1) {
                Line link = new Line(0, 0, 40, 0);
                link.setStroke(Theme.RED);
                link.setStrokeWidth(2);
                link.getStrokeDashArray().setAll(6.0, 5.0);
                ad.sentinel.ui.Motion.flowObserved(link);
                StackPane wrap = new StackPane(link);
                HBox.setHgrow(wrap, Priority.ALWAYS);
                wrap.setMinWidth(30);
                lane.getChildren().add(wrap);
            }
        }
        return lane;
    }

    public record Lane(String label, List<Marker> markers) {
    }

    public record Marker(double position, String label, Color color, boolean wide) {
    }

    /**
     * Swimlanes: one row per source with markers placed by {@code position} (0..1).
     * Used by the forensic timeline and the live monitor.
     */
    public static VBox swimlanes(List<Lane> lanes, String[] axisLabels, double laneHeight) {
        VBox box = new VBox(8);
        for (Lane lane : lanes) {
            javafx.scene.layout.Pane track = new javafx.scene.layout.Pane();
            track.setMinHeight(laneHeight);
            track.setPrefHeight(laneHeight);
            track.getStyleClass().add("lane-track");
            HBox.setHgrow(track, Priority.ALWAYS);
            for (Marker marker : lane.markers()) {
                Region block = Ui.colorBlock(marker.color(), marker.wide() ? 26 : 8, laneHeight - 8, 4);
                block.layoutYProperty().bind(track.heightProperty().subtract(block.getPrefHeight()).divide(2));
                track.widthProperty().addListener((o, a, b) ->
                        block.setLayoutX(Math.max(0, marker.position() * (b.doubleValue() - block.getPrefWidth()))));
                if (marker.label() != null) {
                    javafx.scene.control.Tooltip.install(block, Ui.tip(marker.label()));
                }
                track.getChildren().add(block);
            }
            javafx.scene.control.Label label = Ui.lbl(lane.label(), "tiny", "t-muted");
            label.setMinWidth(104);
            label.setPrefWidth(104);
            box.getChildren().add(Ui.row(10, label, track));
        }
        if (axisLabels != null) {
            HBox axis = Charts.axis(axisLabels);
            box.getChildren().add(Ui.row(10, Ui.gap(104), axisGrow(axis)));
        }
        return box;
    }

    private static HBox axisGrow(HBox axis) {
        HBox.setHgrow(axis, Priority.ALWAYS);
        return axis;
    }

    private static String hex(Color c) {
        return String.format("rgba(%d,%d,%d,%.2f)",
                (int) Math.round(c.getRed() * 255), (int) Math.round(c.getGreen() * 255),
                (int) Math.round(c.getBlue() * 255), c.getOpacity());
    }
}
