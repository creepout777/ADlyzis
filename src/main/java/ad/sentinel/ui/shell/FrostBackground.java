package ad.sentinel.ui.shell;

import ad.sentinel.ui.Motion;
import ad.sentinel.ui.Theme;
import javafx.scene.CacheHint;
import javafx.scene.canvas.Canvas;
import javafx.scene.image.Image;
import javafx.scene.image.WritableImage;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Region;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.ImagePattern;
import javafx.scene.paint.RadialGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;

/**
 * The 125&deg; gradient, three drifting blobs and the 72 px grid, on their own
 * layer so the pages above never re-layout while the blobs move.
 *
 * <p>Kept deliberately cheap: the grid is one rectangle filled with a tiled 72 px
 * image instead of a few hundred {@code Line} nodes, and each blob is a cached
 * bitmap, so a drift frame is three blits rather than a re-rasterised gradient.
 */
public class FrostBackground extends Pane {

    private static Image gridTile;

    private final Rectangle grid = new Rectangle();
    /* aurora: four soft colour fields for the translucent glass cards to sit over */
    private final Circle blue = blob(Theme.BLOB_BLUE, 440, 0.85);
    private final Circle violet = blob(Theme.BLOB_VIOLET, 460, 0.9);
    private final Circle pink = blob(Theme.BLOB_PINK, 360, 0.85);
    private final Circle cyan = blob(Theme.BLOB_CYAN, 330, 0.75);
    /* small touches of the status colours, kept lighter so blue and violet still lead */
    private final Circle amber = blob(Theme.BLOB_AMBER, 250, 0.6);
    private final Circle green = blob(Theme.BLOB_GREEN, 240, 0.55);
    private final Circle red = blob(Theme.BLOB_RED, 220, 0.45);
    private final Rectangle clip = new Rectangle();

    public FrostBackground() {
        getStyleClass().add("frost-root");
        setMinSize(0, 0);
        setMouseTransparent(true);

        grid.setFill(new ImagePattern(gridTile(), 0, 0, 28, 28, false));
        grid.setMouseTransparent(true);

        getChildren().addAll(blue, violet, pink, cyan, amber, green, red, grid);
        setClip(clip);

        widthProperty().addListener((o, a, b) -> relayout());
        heightProperty().addListener((o, a, b) -> relayout());

        Motion.drift(blue, 140, 90, 1.0, 1.18, 26);
        Motion.drift(violet, -160, -70, 1.1, 0.92, 30);
        Motion.drift(pink, 90, -120, 1.0, 1.0, 22);
        Motion.drift(cyan, -110, 80, 1.0, 1.0, 34);
        Motion.drift(amber, -70, 90, 1.0, 1.0, 38);
        Motion.drift(green, 80, -70, 1.0, 1.0, 36);
        Motion.drift(red, -60, -60, 1.0, 1.0, 40);
    }

    private void relayout() {
        double w = getWidth();
        double h = getHeight();
        clip.setWidth(w);
        clip.setHeight(h);
        grid.setWidth(w);
        grid.setHeight(h);
        place(blue, -0.12, -0.18);
        place(violet, 0.55, 0.30);
        place(pink, 0.20, 0.62);
        place(cyan, 0.78, -0.12);
        place(amber, 0.46, 0.80);
        place(green, 0.02, 0.38);
        place(red, 0.88, 0.70);
    }

    /** A 28 px tile with one soft dot: a quiet dot field instead of hard grid lines. */
    private static Image gridTile() {
        if (gridTile == null) {
            Canvas canvas = new Canvas(28, 28);
            var g = canvas.getGraphicsContext2D();
            g.setFill(Theme.GRID_LINE);
            g.fillOval(13, 13, 2, 2);
            WritableImage image = new WritableImage(28, 28);
            var params = new javafx.scene.SnapshotParameters();
            params.setFill(Color.TRANSPARENT);
            gridTile = canvas.snapshot(params, image);
        }
        return gridTile;
    }

    private Circle blob(Color color, double radius, double opacity) {
        Circle c = new Circle(radius);
        c.setFill(new RadialGradient(0, 0, 0.5, 0.5, 0.5, true, CycleMethod.NO_CYCLE,
                new Stop(0, color),
                new Stop(0.67, Color.color(color.getRed(), color.getGreen(), color.getBlue(), 0))));
        c.setOpacity(opacity);
        c.setMouseTransparent(true);
        c.setCache(true);
        c.setCacheHint(CacheHint.QUALITY);
        return c;
    }

    private void place(Circle blob, double fx, double fy) {
        blob.setCenterX(getWidth() * fx + blob.getRadius());
        blob.setCenterY(getHeight() * fy + blob.getRadius());
    }

    /** Helper for pages that need the same gradient without the blobs. */
    public static Region gradientOnly() {
        Region region = new Region();
        region.getStyleClass().add("frost-root");
        return region;
    }
}
