package ad.sentinel.ui.components;

import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.layout.Pane;

import java.util.ArrayList;
import java.util.List;

/**
 * A CSS-flexbox-style wrapping row, which is what every mockup uses
 * ({@code display:flex;flex-wrap:wrap;gap:18px} with {@code flex:<grow> 1 <basis>}).
 * Children keep their basis width as a minimum, wrap to the next line when they
 * no longer fit, and share the leftover width of their line by grow factor — so
 * cards wrap instead of overflowing between 1280 and 1920 px.
 */
public class FlexRow extends Pane {

    private static final String GROW = "flexrow.grow";
    private static final String BASIS = "flexrow.basis";

    private final double hgap;
    private final double vgap;

    public FlexRow() {
        this(18, 18);
    }

    public FlexRow(double hgap, double vgap) {
        this.hgap = hgap;
        this.vgap = vgap;
        getStyleClass().add("flex-row");
    }

    /** {@code flex: grow 1 basis} for one child. */
    public static void setFlex(Node child, double grow, double basis) {
        child.getProperties().put(GROW, grow);
        child.getProperties().put(BASIS, basis);
    }

    public static FlexRow of(double gap, Node... children) {
        FlexRow row = new FlexRow(gap, gap);
        row.getChildren().addAll(children);
        return row;
    }

    /** Adds a child with its flex settings in one call. */
    public FlexRow add(Node child, double grow, double basis) {
        setFlex(child, grow, basis);
        getChildren().add(child);
        return this;
    }

    private static double grow(Node child) {
        Object v = child.getProperties().get(GROW);
        return v instanceof Double d ? d : 1;
    }

    private double basis(Node child) {
        Object v = child.getProperties().get(BASIS);
        return v instanceof Double d ? d : child.prefWidth(-1);
    }

    private List<List<Node>> lines(double width) {
        List<List<Node>> lines = new ArrayList<>();
        List<Node> current = new ArrayList<>();
        double used = 0;
        for (Node child : getManagedChildren()) {
            double b = Math.min(basis(child), width);
            if (!current.isEmpty() && used + hgap + b > width + 0.5) {
                lines.add(current);
                current = new ArrayList<>();
                used = 0;
            }
            used += (current.isEmpty() ? 0 : hgap) + b;
            current.add(child);
        }
        if (!current.isEmpty()) {
            lines.add(current);
        }
        return lines;
    }

    private double[] widths(List<Node> line, double width) {
        double gaps = hgap * (line.size() - 1);
        double sumBasis = 0;
        double sumGrow = 0;
        for (Node child : line) {
            sumBasis += Math.min(basis(child), width);
            sumGrow += grow(child);
        }
        double extra = Math.max(0, width - gaps - sumBasis);
        double[] out = new double[line.size()];
        for (int i = 0; i < line.size(); i++) {
            Node child = line.get(i);
            double share = sumGrow <= 0 ? 0 : extra * (grow(child) / sumGrow);
            out[i] = Math.min(basis(child), width) + share;
        }
        return out;
    }

    @Override
    protected void layoutChildren() {
        Insets in = getInsets();
        double width = Math.max(1, getWidth() - in.getLeft() - in.getRight());
        double y = in.getTop();
        for (List<Node> line : lines(width)) {
            double[] w = widths(line, width);
            double height = 0;
            for (int i = 0; i < line.size(); i++) {
                height = Math.max(height, line.get(i).prefHeight(w[i]));
            }
            double x = in.getLeft();
            for (int i = 0; i < line.size(); i++) {
                line.get(i).resizeRelocate(Math.round(x), Math.round(y), Math.round(w[i]), Math.round(height));
                x += w[i] + hgap;
            }
            y += height + vgap;
        }
    }

    @Override
    protected double computePrefHeight(double width) {
        Insets in = getInsets();
        double w = width < 0 ? getWidth() : width;
        w = Math.max(1, w - in.getLeft() - in.getRight());
        double total = in.getTop() + in.getBottom();
        List<List<Node>> lines = lines(w);
        for (int l = 0; l < lines.size(); l++) {
            List<Node> line = lines.get(l);
            double[] cw = widths(line, w);
            double height = 0;
            for (int i = 0; i < line.size(); i++) {
                height = Math.max(height, line.get(i).prefHeight(cw[i]));
            }
            total += height + (l < lines.size() - 1 ? vgap : 0);
        }
        return total;
    }

    @Override
    protected double computeMinHeight(double width) {
        return computePrefHeight(width);
    }

    @Override
    protected double computeMinWidth(double height) {
        double max = 0;
        for (Node child : getManagedChildren()) {
            max = Math.max(max, basis(child));
        }
        Insets in = getInsets();
        return max + in.getLeft() + in.getRight();
    }

    @Override
    protected double computePrefWidth(double height) {
        double sum = 0;
        var kids = getManagedChildren();
        for (Node child : kids) {
            sum += basis(child);
        }
        Insets in = getInsets();
        return sum + hgap * Math.max(0, kids.size() - 1) + in.getLeft() + in.getRight();
    }
}
