package ad.sentinel.ui.components;

import ad.sentinel.ui.Motion;
import javafx.scene.Node;
import javafx.scene.layout.VBox;

/**
 * The frosted card every screen is built from: {@code rgba(255,255,255,.58)} fill,
 * 1 px white border, radius 22, soft shadow, 18/20 padding.
 *
 * <p>JavaFX has no backdrop blur. The brief allows dropping the blur and keeping
 * the semi-opaque white fill over the animated background, which is what this does:
 * it keeps the frosted look at 60 fps with dozens of cards per screen and no
 * snapshot invalidation while the blobs drift.
 */
public class GlassCard extends VBox {

    public GlassCard(double spacing) {
        super(spacing);
        getStyleClass().addAll("glass", "card-pad-lg");
        /* Cached at rest so the 32 px shadow is blurred once instead of on every
           frame the background drifts; Motion drops the cache while the card moves
           so the text is never a stretched bitmap. */
        setCache(true);
        setCacheHint(javafx.scene.CacheHint.QUALITY);
        Motion.hoverLift(this);
    }

    public GlassCard() {
        this(12);
    }

    /** Card with the standard heading row on top. */
    public static GlassCard titled(String title, String caption, Node... body) {
        GlassCard card = new GlassCard(12);
        card.getChildren().add(Ui.cardHeader(title, caption, null));
        card.getChildren().addAll(body);
        return card;
    }

    /** Card with a heading row that has a trailing node (chip, button, link). */
    public static GlassCard titledWith(String title, String caption, Node trailing, Node... body) {
        GlassCard card = new GlassCard(12);
        card.getChildren().add(Ui.cardHeader(title, caption, trailing));
        card.getChildren().addAll(body);
        return card;
    }

    public static GlassCard plain(Node... body) {
        GlassCard card = new GlassCard(12);
        card.getChildren().addAll(body);
        return card;
    }

    public GlassCard with(Node... body) {
        getChildren().addAll(body);
        return this;
    }

    /** Flex settings for this card inside a {@link FlexRow}. */
    public GlassCard flex(double grow, double basis) {
        FlexRow.setFlex(this, grow, basis);
        return this;
    }
}
