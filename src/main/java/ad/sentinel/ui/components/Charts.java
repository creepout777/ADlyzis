package ad.sentinel.ui.components;

import ad.sentinel.ui.Motion;
import ad.sentinel.ui.Theme;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundFill;
import javafx.scene.layout.CornerRadii;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.Arc;
import javafx.scene.shape.ArcType;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Line;
import javafx.scene.shape.Polygon;
import javafx.scene.shape.Polyline;
import javafx.scene.shape.Rectangle;
import javafx.scene.shape.StrokeLineCap;

import java.util.List;

/**
 * Charts drawn with shapes, as the brief asks: an area/line chart that draws in,
 * sparklines, donuts that sweep, bar charts and heatmaps. Every chart resizes
 * with its card instead of assuming a fixed width.
 */
public final class Charts {

    private Charts() {
    }

    /* ==================================================================== */
    /*  Area / line chart                                                   */
    /* ==================================================================== */

    /** Area chart with horizontal gridlines, a drawn-in stroke and a faded fill. */
    public static Pane area(double[] values, Color color, double height, int gridLines, double drawDelay) {
        return new AreaPane(values, color, height, gridLines, drawDelay);
    }

    public static Pane area(double[] values, Color color, double height) {
        return area(values, color, height, 3, 0.4);
    }

    /** Two series on one set of axes (model vs rules, baseline vs today). */
    public static Pane area2(double[] a, Color colorA, double[] b, Color colorB, double height) {
        AreaPane pane = new AreaPane(a, colorA, height, 3, 0.4);
        pane.addSeries(b, colorB);
        return pane;
    }

    private static final class AreaPane extends Pane {
        private final double[] values;
        private final Color color;
        private final int gridLines;
        private final double drawDelay;
        private final List<double[]> extraValues = new java.util.ArrayList<>();
        private final List<Color> extraColors = new java.util.ArrayList<>();
        private boolean animated;

        AreaPane(double[] values, Color color, double height, int gridLines, double drawDelay) {
            this.values = values;
            this.color = color;
            this.gridLines = gridLines;
            this.drawDelay = drawDelay;
            setMinHeight(height);
            setPrefHeight(height);
            setMaxHeight(height);
            widthProperty().addListener((o, a, b) -> rebuild());
            heightProperty().addListener((o, a, b) -> rebuild());
        }

        void addSeries(double[] v, Color c) {
            extraValues.add(v);
            extraColors.add(c);
            rebuild();
        }

        private void rebuild() {
            double w = getWidth();
            double h = getHeight();
            if (w <= 1 || h <= 1) {
                return;
            }
            getChildren().clear();
            for (int i = 1; i <= gridLines; i++) {
                double y = h * i / (gridLines + 1.0);
                Line line = new Line(0, y, w, y);
                line.setStroke(Theme.ROW_LINE);
                getChildren().add(line);
            }
            plot(values, color, true);
            for (int i = 0; i < extraValues.size(); i++) {
                plot(extraValues.get(i), extraColors.get(i), false);
            }
            animated = true;
        }

        private void plot(double[] v, Color c, boolean withFill) {
            double w = getWidth();
            double h = getHeight();
            double max = 1;
            for (double[] series : all()) {
                for (double d : series) {
                    max = Math.max(max, d);
                }
            }
            double pad = 6;
            int n = v.length;
            double[] xs = new double[n];
            double[] ys = new double[n];
            for (int i = 0; i < n; i++) {
                xs[i] = n == 1 ? 0 : w * i / (n - 1.0);
                ys[i] = h - pad - (h - 2 * pad) * (v[i] / max);
            }
            if (withFill) {
                Polygon fill = new Polygon();
                for (int i = 0; i < n; i++) {
                    fill.getPoints().addAll(xs[i], ys[i]);
                }
                fill.getPoints().addAll(w, h, 0.0, h);
                fill.setFill(new LinearGradient(0, 0, 0, 1, true, CycleMethod.NO_CYCLE,
                        new Stop(0, Color.color(c.getRed(), c.getGreen(), c.getBlue(), 0.28)),
                        new Stop(1, Color.color(c.getRed(), c.getGreen(), c.getBlue(), 0.0))));
                fill.setStrokeWidth(0);
                getChildren().add(fill);
                if (!animated) {
                    Motion.fadeIn(fill, 1.2, drawDelay);
                }
            }
            Polyline line = new Polyline();
            for (int i = 0; i < n; i++) {
                line.getPoints().addAll(xs[i], ys[i]);
            }
            line.setStroke(c);
            line.setStrokeWidth(2.2);
            line.setFill(null);
            line.setStrokeLineCap(StrokeLineCap.ROUND);
            getChildren().add(line);
            if (!animated) {
                Motion.drawIn(line, length(xs, ys), 2.4, drawDelay);
            }
        }

        private List<double[]> all() {
            List<double[]> list = new java.util.ArrayList<>();
            list.add(values);
            list.addAll(extraValues);
            return list;
        }
    }

    static double length(double[] xs, double[] ys) {
        double total = 0;
        for (int i = 1; i < xs.length; i++) {
            total += Math.hypot(xs[i] - xs[i - 1], ys[i] - ys[i - 1]);
        }
        return total;
    }

    /* ==================================================================== */
    /*  Sparkline                                                           */
    /* ==================================================================== */

    public static Pane sparkline(double[] values, Color color, double width, double height) {
        Pane pane = new Pane();
        pane.setMinSize(width, height);
        pane.setPrefSize(width, height);
        pane.setMaxSize(width, height);
        double max = 1;
        for (double d : values) {
            max = Math.max(max, d);
        }
        int n = values.length;
        double[] xs = new double[n];
        double[] ys = new double[n];
        Polyline line = new Polyline();
        for (int i = 0; i < n; i++) {
            xs[i] = n == 1 ? 0 : width * i / (n - 1.0);
            ys[i] = height - 2 - (height - 4) * (values[i] / max);
            line.getPoints().addAll(xs[i], ys[i]);
        }
        line.setStroke(color);
        line.setStrokeWidth(1.8);
        line.setFill(null);
        line.setStrokeLineCap(StrokeLineCap.ROUND);
        pane.getChildren().add(line);
        Motion.drawIn(line, length(xs, ys), 1.8, 0.3);
        return pane;
    }

    /* ==================================================================== */
    /*  Donut                                                               */
    /* ==================================================================== */

    public record Slice(String label, double value, Color color) {
    }

    /** Donut that sweeps its slices in; {@code centre} is laid over the hole. */
    public static StackPane donut(List<Slice> slices, double size, double thickness, Node centre) {
        Group arcs = new Group();
        double total = slices.stream().mapToDouble(Slice::value).sum();
        double radius = (size - thickness) / 2;
        Circle track = new Circle(radius);
        track.setFill(Color.TRANSPARENT);
        track.setStroke(Color.web("#EEF0F8"));
        track.setStrokeWidth(thickness);
        arcs.getChildren().add(track);

        double start = 90;
        double delay = 0.2;
        for (Slice slice : slices) {
            double extent = total <= 0 ? 0 : -360.0 * (slice.value() / total);
            Arc arc = new Arc(0, 0, radius, radius, start, 0);
            arc.setType(ArcType.OPEN);
            arc.setFill(Color.TRANSPARENT);
            arc.setStroke(slice.color());
            arc.setStrokeWidth(thickness);
            arc.setStrokeLineCap(StrokeLineCap.BUTT);
            arcs.getChildren().add(arc);
            Motion.sweep(arc, extent, delay);
            start += extent;
            delay += 0.08;
        }
        StackPane stack = new StackPane(arcs);
        if (centre != null) {
            /* A StackPane stretches a resizable child to the whole ring box, and a
               VBox then lays its text out top-left, on top of the stroke. Pinning
               the centre node to its preferred size puts it back in the hole. */
            if (centre instanceof javafx.scene.layout.VBox column) {
                column.setAlignment(javafx.geometry.Pos.CENTER);
            }
            if (centre instanceof javafx.scene.layout.Region region) {
                region.setMaxSize(javafx.scene.layout.Region.USE_PREF_SIZE,
                        javafx.scene.layout.Region.USE_PREF_SIZE);
            }
            centre.setMouseTransparent(true);
            StackPane.setAlignment(centre, javafx.geometry.Pos.CENTER);
            stack.getChildren().add(centre);
        }
        stack.setMinSize(size, size);
        stack.setPrefSize(size, size);
        stack.setMaxSize(size, size);
        return stack;
    }

    /** Single-value ring (coverage, confidence). */
    public static StackPane ring(double percent, double size, double thickness, Color color, Node centre) {
        return donut(List.of(new Slice("", percent, color), new Slice("", 100 - percent, Color.TRANSPARENT)),
                size, thickness, centre);
    }

    /* ==================================================================== */
    /*  Bars                                                                */
    /* ==================================================================== */

    public record Bar(String label, double value, Color color) {
    }

    /** Vertical bar chart with counted-up heights and labels underneath. */
    public static VBox bars(List<Bar> bars, double height, boolean showValues) {
        double max = bars.stream().mapToDouble(Bar::value).max().orElse(1);
        HBox row = new HBox(8);
        row.setAlignment(Pos.BOTTOM_LEFT);
        row.setMinHeight(height);
        row.setPrefHeight(height);
        for (Bar bar : bars) {
            Region fill = new Region();
            double h = max <= 0 ? 0 : (height - 18) * (bar.value() / max);
            fill.setBackground(new Background(new BackgroundFill(bar.color(), new CornerRadii(6, 6, 2, 2, false),
                    Insets.EMPTY)));
            fill.setMinHeight(h);
            fill.setPrefHeight(h);
            fill.setMaxHeight(h);
            fill.layoutBoundsProperty().addListener((o, was, now) -> {
                if (fill.getClip() == null && now.getWidth() > 0) {
                    Motion.revealUp(fill, now.getWidth(), h, 0.9, 0.25);
                }
            });
            VBox column = new VBox(4);
            column.setAlignment(Pos.BOTTOM_CENTER);
            if (showValues) {
                Label value = Ui.lbl(String.valueOf(Math.round(bar.value())), "tiny", "strong");
                column.getChildren().add(value);
            }
            column.getChildren().addAll(Ui.vgrow(), fill, Ui.lbl(bar.label(), "tiny", "t-muted"));
            HBox.setHgrow(column, javafx.scene.layout.Priority.ALWAYS);
            column.setFillWidth(true);
            row.getChildren().add(column);
        }
        return new VBox(row);
    }

    /** Horizontal bars: label, track, value — used for top-N lists. */
    public static VBox hBars(List<Bar> bars, double labelWidth) {
        double max = bars.stream().mapToDouble(Bar::value).max().orElse(1);
        VBox box = new VBox(9);
        for (Bar bar : bars) {
            Label label = Ui.lbl(bar.label(), "small");
            label.setMinWidth(labelWidth);
            label.setPrefWidth(labelWidth);
            StackPane track = ScoreBar.flexible(max <= 0 ? 0 : bar.value() / max * 100, 8, bar.color());
            HBox.setHgrow(track, javafx.scene.layout.Priority.ALWAYS);
            Label value = Ui.lbl(String.valueOf(Math.round(bar.value())), "tiny", "strong");
            value.setMinWidth(28);
            box.getChildren().add(Ui.row(10, label, track, value));
        }
        return box;
    }

    /* ==================================================================== */
    /*  Heatmap                                                             */
    /* ==================================================================== */

    /**
     * Hour-by-day heatmap. {@code values[row][col]} in 0..1; cells tint from the
     * track colour to {@code color}.
     */
    public static VBox heatmap(String[] rowLabels, String[] colLabels, double[][] values,
                               Color color, double cell, double gap) {
        return heatmap(rowLabels, colLabels, values, color, null, null, cell, gap);
    }

    /**
     * Heat map where cells flagged in {@code alert} are drawn in
     * {@code alertColor} instead: the behaviour baseline uses it for the hours
     * an account has never been seen in.
     */
    public static VBox heatmap(String[] rowLabels, String[] colLabels, double[][] values,
                               Color color, Color alertColor, boolean[][] alert,
                               double cell, double gap) {
        VBox box = new VBox(gap);
        for (int r = 0; r < values.length; r++) {
            HBox row = new HBox(gap);
            row.setAlignment(Pos.CENTER_LEFT);
            if (rowLabels != null) {
                Label label = Ui.lbl(rowLabels[r], "tiny", "t-muted");
                label.setMinWidth(34);
                label.setPrefWidth(34);
                row.getChildren().add(label);
            }
            for (int c = 0; c < values[r].length; c++) {
                double v = Math.max(0, Math.min(1, values[r][c]));
                boolean flagged = alert != null && alert[r][c];
                Color fill = Theme.TRACK.interpolate(flagged ? alertColor : color,
                        flagged ? Math.max(0.55, v) : v);
                Region block = Ui.colorBlock(fill, cell, cell, 4);
                javafx.scene.control.Tooltip.install(block, Ui.tip(colLabels == null
                        ? String.valueOf(Math.round(v * 100))
                        : colLabels[c] + " · " + Math.round(v * 100)));
                row.getChildren().add(block);
            }
            box.getChildren().add(row);
        }
        if (colLabels != null) {
            HBox labels = new HBox(gap);
            labels.setAlignment(Pos.CENTER_LEFT);
            if (rowLabels != null) {
                labels.getChildren().add(Ui.gap(34));
            }
            for (String colLabel : colLabels) {
                Label l = Ui.lbl(colLabel, "tiny", "t-muted");
                l.setMinWidth(cell);
                l.setPrefWidth(cell);
                l.setAlignment(Pos.CENTER);
                labels.getChildren().add(l);
            }
            box.getChildren().add(labels);
        }
        return box;
    }

    /* ==================================================================== */
    /*  Axis labels                                                         */
    /* ==================================================================== */

    /** Mono 10 px axis row, evenly spread. */
    public static HBox axis(String... labels) {
        HBox row = new HBox();
        for (int i = 0; i < labels.length; i++) {
            Label l = Ui.mono(labels[i], "axis-label");
            row.getChildren().add(l);
            if (i < labels.length - 1) {
                row.getChildren().add(Ui.grow());
            }
        }
        return row;
    }

    /** Legend entry: coloured swatch plus text. */
    public static HBox legend(Color color, String text) {
        return Ui.row(6, Ui.colorBlock(color, 10, 10, 3), Ui.lbl(text, "tiny", "t-muted"));
    }

    /** Dashed legend entry for observed / theoretical paths. */
    public static HBox legendDash(Color color, String text, boolean dashed) {
        Line line = new Line(0, 0, 18, 0);
        line.setStroke(color);
        line.setStrokeWidth(2.2);
        if (dashed) {
            line.getStrokeDashArray().setAll(5.0, 4.0);
        }
        return Ui.row(6, line, Ui.lbl(text, "tiny", "t-muted"));
    }

    /** Rounded clip for charts that must not paint outside their card. */
    public static void clip(Region region) {
        Rectangle clip = new Rectangle();
        clip.widthProperty().bind(region.widthProperty());
        clip.heightProperty().bind(region.heightProperty());
        region.setClip(clip);
    }
}
