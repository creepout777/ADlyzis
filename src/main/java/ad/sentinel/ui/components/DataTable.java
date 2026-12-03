package ad.sentinel.ui.components;

import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

import java.util.List;
import java.util.function.Consumer;

/**
 * Lightweight table: a header row plus hairline-separated rows of nodes, with
 * column widths given as weights that sum to 1. Rows highlight on hover and can
 * be clicked to open a details panel.
 */
public class DataTable extends VBox {

    private final double[] weights;
    private final double gap;

    public DataTable(String[] headers, double[] weights) {
        this(headers, weights, 12);
    }

    public DataTable(String[] headers, double[] weights, double gap) {
        super(0);
        this.weights = weights;
        this.gap = gap;
        getStyleClass().add("data-table");
        if (headers != null) {
            HBox head = new HBox(gap);
            head.getStyleClass().add("data-table-headrow");
            for (int i = 0; i < headers.length; i++) {
                Label label = Ui.lbl(headers[i], "data-table-head");
                label.setAlignment(alignFor(i, headers.length));
                head.getChildren().add(cell(label, head, i));
            }
            getChildren().add(head);
        }
    }

    private Pos alignFor(int index, int count) {
        return index == count - 1 && count > 2 ? Pos.CENTER_RIGHT : Pos.CENTER_LEFT;
    }

    private Node cell(Node content, HBox row, int index) {
        StackPane holder = new StackPane(content);
        StackPane.setAlignment(content, alignFor(index, weights.length));
        holder.setAlignment(alignFor(index, weights.length));
        holder.setMinWidth(0);
        double weight = index < weights.length ? weights[index] : 1.0 / weights.length;
        double gaps = gap * (weights.length - 1);
        holder.prefWidthProperty().bind(row.widthProperty().subtract(gaps).multiply(weight));
        holder.maxWidthProperty().bind(holder.prefWidthProperty());
        return holder;
    }

    /** Appends a row; the first row has no top hairline. */
    public DataTable row(Node... cells) {
        return row(null, cells);
    }

    public DataTable row(Consumer<HBox> onClick, Node... cells) {
        HBox row = new HBox(gap);
        row.setAlignment(Pos.CENTER_LEFT);
        row.getStyleClass().add("data-table-row");
        if (getChildren().isEmpty()) {
            row.getStyleClass().add("data-table-row-first");
        }
        for (int i = 0; i < cells.length; i++) {
            row.getChildren().add(cell(cells[i], row, i));
        }
        if (onClick != null) {
            row.setCursor(javafx.scene.Cursor.HAND);
            row.setOnMouseClicked(e -> onClick.accept(row));
            row.setFocusTraversable(true);
            row.setOnKeyPressed(e -> {
                if (e.getCode() == javafx.scene.input.KeyCode.ENTER
                        || e.getCode() == javafx.scene.input.KeyCode.SPACE) {
                    onClick.accept(row);
                }
            });
        }
        getChildren().add(row);
        return this;
    }

    /** Convenience: a row of plain text cells. */
    public DataTable textRow(String... values) {
        Node[] cells = new Node[values.length];
        for (int i = 0; i < values.length; i++) {
            cells[i] = Ui.lbl(values[i], "small");
        }
        return row(cells);
    }

    public static DataTable build(String[] headers, double[] weights, List<Node[]> rows) {
        DataTable table = new DataTable(headers, weights);
        rows.forEach(table::row);
        return table;
    }
}
