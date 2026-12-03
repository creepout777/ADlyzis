package ad.sentinel.ui.shell;

import ad.sentinel.ui.components.GlassCard;
import ad.sentinel.ui.components.Ui;
import javafx.scene.Node;

import java.util.List;

/** Scaffold used while a screen is still being built. */
public class PlaceholderScreen extends Screen {

    private final Route route;

    public PlaceholderScreen(Route route) {
        this.route = route;
    }

    @Override
    public Route route() {
        return route;
    }

    @Override
    protected String pageTitle() {
        return route.title();
    }

    @Override
    protected String pageSubtitle() {
        return "This screen is part of a later build step.";
    }

    @Override
    protected List<Node> rows() {
        GlassCard card = GlassCard.titledWith(route.title(), route.group().label(),
                Ui.lbl("Not built yet", "placeholder-badge"),
                Ui.wrapped("The layout for this screen comes from mockups/" + route.title() + ".dc.html.",
                        520, "placeholder-note"));
        card.flex(1, 520);
        return List.of(row(card));
    }
}
