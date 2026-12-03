package ad.sentinel.ui.components;

import ad.sentinel.ui.Motion;
import ad.sentinel.ui.Theme;
import javafx.geometry.Pos;
import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.CubicCurve;
import javafx.scene.shape.Line;
import javafx.scene.shape.Shape;
import javafx.scene.text.Text;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Node/edge graph for the AD universe, relationship, attack-path and blast-radius
 * screens. Positions are given in a 0..1 coordinate space so the graph scales with
 * its card. Edge kinds follow the colour rule: red flowing = observed,
 * amber dashed = theoretical, green dashed = removed by hardening.
 */
public class GraphView extends Pane {

    public enum EdgeKind { OBSERVED, THEORETICAL, REMOVED, PLAIN }

    public record GNode(String id, String label, double x, double y, double radius,
                        Color fill, Color stroke, boolean halo, String tooltip) {
    }

    public record GEdge(String from, String to, EdgeKind kind, String label, boolean curved) {
    }

    private final List<GNode> nodes = new ArrayList<>();
    private final List<GEdge> edges = new ArrayList<>();
    private final Map<String, GNode> byId = new LinkedHashMap<>();
    private boolean built;

    public GraphView(double height) {
        setMinHeight(height);
        setPrefHeight(height);
        getStyleClass().add("graph-view");
        widthProperty().addListener((o, a, b) -> rebuild());
        heightProperty().addListener((o, a, b) -> rebuild());
    }

    public GraphView node(GNode node) {
        nodes.add(node);
        byId.put(node.id(), node);
        return this;
    }

    public GraphView node(String id, String label, double x, double y, double radius, Color fill) {
        return node(new GNode(id, label, x, y, radius, fill, null, false, null));
    }

    public GraphView edge(String from, String to, EdgeKind kind) {
        edges.add(new GEdge(from, to, kind, null, true));
        return this;
    }

    public GraphView edge(GEdge edge) {
        edges.add(edge);
        return this;
    }

    private void rebuild() {
        double w = getWidth();
        double h = getHeight();
        if (w <= 1 || h <= 1) {
            return;
        }
        getChildren().clear();
        double padX = 26;
        double padY = 22;
        Map<String, double[]> pos = new LinkedHashMap<>();
        for (GNode n : nodes) {
            pos.put(n.id(), new double[]{padX + n.x() * (w - 2 * padX), padY + n.y() * (h - 2 * padY)});
        }

        for (GEdge e : edges) {
            double[] a = pos.get(e.from());
            double[] b = pos.get(e.to());
            if (a == null || b == null) {
                continue;
            }
            Shape shape;
            if (e.curved()) {
                CubicCurve curve = new CubicCurve();
                curve.setStartX(a[0]);
                curve.setStartY(a[1]);
                curve.setEndX(b[0]);
                curve.setEndY(b[1]);
                double lift = Math.min(70, Math.abs(b[0] - a[0]) * 0.45 + 18);
                double dir = a[1] <= b[1] ? -1 : 1;
                curve.setControlX1(a[0] + (b[0] - a[0]) * 0.3);
                curve.setControlY1(a[1] + dir * lift * 0.6);
                curve.setControlX2(a[0] + (b[0] - a[0]) * 0.7);
                curve.setControlY2(b[1] + dir * lift * 0.6);
                shape = curve;
            } else {
                shape = new Line(a[0], a[1], b[0], b[1]);
            }
            shape.setFill(null);
            shape.setStrokeWidth(2.0);
            switch (e.kind()) {
                case OBSERVED -> {
                    shape.setStroke(Theme.RED);
                    shape.setStrokeWidth(2.4);
                    Motion.flowObserved(shape);
                }
                case THEORETICAL -> {
                    shape.setStroke(Theme.AMBER);
                    Motion.flowTheoretical(shape);
                }
                case REMOVED -> {
                    shape.setStroke(Theme.GREEN);
                    shape.getStrokeDashArray().setAll(6.0, 6.0);
                    shape.setOpacity(0.85);
                }
                case PLAIN -> shape.setStroke(Color.web("#C9D2EA"));
            }
            getChildren().add(shape);
            if (e.label() != null) {
                Label label = Ui.lbl(e.label(), "tiny", "t-muted");
                label.setLayoutX((a[0] + b[0]) / 2 - 24);
                label.setLayoutY((a[1] + b[1]) / 2 - 20);
                getChildren().add(label);
            }
        }

        for (GNode n : nodes) {
            double[] p = pos.get(n.id());
            Group group = new Group();
            if (n.halo()) {
                Circle halo = new Circle(n.radius() * 1.9);
                halo.setFill(Color.color(n.fill().getRed(), n.fill().getGreen(), n.fill().getBlue(), 0.35));
                group.getChildren().add(halo);
                Motion.halo(halo, 2.8);
            }
            Circle circle = new Circle(n.radius(), n.fill());
            if (n.stroke() != null) {
                circle.setStroke(n.stroke());
                circle.setStrokeWidth(2);
            }
            group.getChildren().add(circle);
            group.setLayoutX(p[0]);
            group.setLayoutY(p[1]);
            if (n.tooltip() != null) {
                Tooltip.install(group, Ui.tip(n.tooltip()));
            }
            getChildren().add(group);

            if (n.label() != null && !n.label().isBlank()) {
                Text text = new Text(n.label());
                text.getStyleClass().add("graph-label");
                text.setFill(Theme.TEXT);
                text.setStyle("-fx-font-size: 10px;");
                text.applyCss();
                double tw = text.getLayoutBounds().getWidth();
                text.setLayoutX(p[0] - tw / 2);
                text.setLayoutY(p[1] + n.radius() + 14);
                getChildren().add(text);
            }
        }
        built = true;
    }

    public boolean isBuilt() {
        return built;
    }

    /** Node pill used by the smaller "path" strips: a dot, a label and a chevron. */
    public static StackPane pathNode(String label, Color color, double radius) {
        Circle circle = new Circle(radius, color);
        Label text = Ui.lbl(label, "tiny");
        StackPane stack = new StackPane(circle, text);
        stack.setAlignment(Pos.CENTER);
        return stack;
    }

    /** Legend for the colour rule, used on every path-related screen. */
    public static Node colourRuleLegend() {
        return Ui.row(14,
                Charts.legendDash(Theme.RED, "observed activity", true),
                Charts.legendDash(Theme.AMBER, "theoretical (permission only)", true));
    }
}
