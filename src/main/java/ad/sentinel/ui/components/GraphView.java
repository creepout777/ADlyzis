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

    /**
     * What an AD object is, which decides the glyph drawn inside its node. It is
     * inferred from the node's name, so existing graphs get the right icon without
     * every call site having to say; {@link #kind(String, AdKind)} overrides it.
     */
    public enum AdKind {
        USER(Icons.USER),
        COMPUTER(Icons.MONITOR),
        SERVER(Icons.SERVER),
        GROUP(Icons.USERS),
        SERVICE(Icons.KEY),
        TIER0(Icons.SHIELD),
        DOMAIN(Icons.DOMAIN),
        OU(Icons.OU),
        OBJECT(Icons.DATABASE);

        private final String glyph;

        AdKind(String glyph) {
            this.glyph = glyph;
        }

        public String glyph() {
            return glyph;
        }
    }

    /** Reads an AD object's type out of its name, the way an operator would. */
    public static AdKind kindOf(String name) {
        if (name == null || name.isBlank()) {
            return AdKind.OBJECT;
        }
        String n = name.trim();
        String lower = n.toLowerCase(java.util.Locale.ROOT);
        if (lower.startsWith("svc") || lower.startsWith("sa-") || lower.contains("service account")) {
            return AdKind.SERVICE;
        }
        if (lower.contains("domain admin") || lower.contains("enterprise admin")
                || lower.contains("tier 0") || lower.contains("tier0")
                || lower.contains("schema admin")) {
            return AdKind.TIER0;
        }
        if (startsWithLabelAndNumber(lower, "dc") || lower.contains("domain controller")) {
            return AdKind.SERVER;
        }
        if (lower.startsWith("ou=") || lower.contains("organizational unit")) {
            return AdKind.OU;
        }
        if (lower.endsWith(".local") || lower.startsWith("dc=") || lower.contains("lab.local")) {
            return AdKind.DOMAIN;
        }
        if (startsWithLabelAndNumber(lower, "ws") || startsWithLabelAndNumber(lower, "srv")
                || lower.contains("workstation") || lower.equals("kali")) {
            return AdKind.COMPUTER;
        }
        if (lower.contains("admin") || lower.contains("operator") || lower.contains("group")
                || lower.contains("desk") || lower.contains("staff") || lower.contains("users")) {
            return AdKind.GROUP;
        }
        if (n.contains(".") || n.contains("\\")) {
            return AdKind.USER;
        }
        return n.equals(n.toUpperCase(java.util.Locale.ROOT)) ? AdKind.GROUP : AdKind.USER;
    }

    /** True for host-style names such as {@code dc01}, {@code ws03}, {@code srv2}. */
    private static boolean startsWithLabelAndNumber(String lower, String label) {
        return lower.startsWith(label) && lower.length() > label.length()
                && Character.isDigit(lower.charAt(label.length()));
    }

    /**
     * A graph node drawn as what it actually is: a filled disc in the node's colour
     * with the AD glyph for its type on top, instead of a plain sphere.
     */
    public static Group adBadge(String name, double radius, Color fill, Color stroke, AdKind kind) {
        Group group = new Group();
        Circle circle = new Circle(radius, fill);
        if (stroke != null) {
            circle.setStroke(stroke);
            circle.setStrokeWidth(2);
        }
        group.getChildren().add(circle);

        if (radius >= 7) {
            /* a light disc needs a dark glyph and the other way round */
            double brightness = 0.299 * fill.getRed() + 0.587 * fill.getGreen() + 0.114 * fill.getBlue();
            Color ink = brightness > 0.65
                    ? (stroke != null ? stroke : Theme.TEXT)
                    : Color.WHITE;
            AdKind type = kind != null ? kind : kindOf(name);
            javafx.scene.Node glyph = Icons.icon(type.glyph(), radius * 1.25, ink, 2.1);
            javafx.geometry.Bounds b = glyph.getBoundsInParent();
            glyph.setTranslateX(-(b.getMinX() + b.getWidth() / 2));
            glyph.setTranslateY(-(b.getMinY() + b.getHeight() / 2));
            glyph.setMouseTransparent(true);
            group.getChildren().add(glyph);
        }
        return group;
    }

    public record GNode(String id, String label, double x, double y, double radius,
                        Color fill, Color stroke, boolean halo, String tooltip) {
    }

    public record GEdge(String from, String to, EdgeKind kind, String label, boolean curved) {
    }

    private final List<GNode> nodes = new ArrayList<>();
    private final List<GEdge> edges = new ArrayList<>();
    private final Map<String, GNode> byId = new LinkedHashMap<>();
    private final Map<String, AdKind> kinds = new LinkedHashMap<>();
    private boolean built;

    public GraphView(double height) {
        setMinHeight(height);
        setPrefHeight(height);
        getStyleClass().add("graph-view");
        widthProperty().addListener((o, a, b) -> rebuild());
        heightProperty().addListener((o, a, b) -> rebuild());
    }

    /** Pins one node's AD type, when the name alone does not say it. */
    public GraphView kind(String id, AdKind kind) {
        kinds.put(id, kind);
        return this;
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
            group.getChildren().add(adBadge(
                    n.label() != null && !n.label().isBlank() ? n.label() : n.id(),
                    n.radius(), n.fill(), n.stroke(), kinds.get(n.id())));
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
