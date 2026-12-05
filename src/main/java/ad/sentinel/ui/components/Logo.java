package ad.sentinel.ui.components;

import ad.sentinel.ui.Theme;
import javafx.geometry.Pos;
import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.SnapshotParameters;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.WritableImage;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.FillRule;
import javafx.scene.shape.SVGPath;

/**
 * The Domain Block mark: a hexagon (the AD domain) carved by two bars into an S,
 * with a red dot. Path data from {@code assets/ADlyzis-mark.svg}.
 */
public final class Logo {

    private Logo() {
    }

    private static final String HEX =
            "M50 6 L88 28 V72 L50 94 L12 72 V28 Z M12 35 H64 V46 H12 Z M36 54 H88 V65 H36 Z";

    /** The mark on its own, {@code size} px wide, in one colour plus the red dot. */
    public static Node mark(double size, Color body) {
        SVGPath hex = new SVGPath();
        hex.setContent(HEX);
        hex.setFill(body);
        hex.setFillRule(FillRule.EVEN_ODD);
        Circle dot = new Circle(74, 40.5, 4.5, Theme.BRAND_DOT);
        Group g = new Group(hex, dot);
        double scale = size / 100.0;
        g.setScaleX(scale);
        g.setScaleY(scale);
        return new Group(g);
    }

    /** Sign-in lockup: blue mark plus the "ADlyzis" wordmark. */
    public static HBox lockup() {
        Label word = new Label("ADlyzis");
        word.getStyleClass().add("wordmark");
        HBox box = new HBox(10, mark(34, Theme.BRAND_BLUE), word);
        box.setAlignment(Pos.CENTER_LEFT);
        return box;
    }

    /** Loading screen tile: white mark in a 120 px blue &rarr; violet rounded square. */
    public static StackPane tile(double size, double markSize) {
        StackPane tile = new StackPane(mark(markSize, Color.WHITE));
        tile.getStyleClass().add("splash-mark");
        tile.setMinSize(size, size);
        tile.setPrefSize(size, size);
        tile.setMaxSize(size, size);
        return tile;
    }

    /** Rasterises the app icon for the window / taskbar. */
    public static Image appIcon(int size) {
        StackPane tile = tile(size, size * 0.63);
        tile.setBackground(null);
        tile.setStyle("-fx-background-color: linear-gradient(to bottom right, #2F5BEA, #7A5AF8);"
                + "-fx-background-radius: " + (size * 0.23) + ";");
        new Scene(new Group(tile), size, size, Color.TRANSPARENT);
        tile.applyCss();
        tile.layout();
        SnapshotParameters params = new SnapshotParameters();
        params.setFill(Color.TRANSPARENT);
        return tile.snapshot(params, new WritableImage(size, size));
    }
}
