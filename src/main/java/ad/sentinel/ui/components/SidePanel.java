package ad.sentinel.ui.components;

import ad.sentinel.ui.Motion;
import ad.sentinel.ui.Theme;
import javafx.scene.Node;
import javafx.scene.layout.VBox;

/**
 * Details panel that slides in from the right when a row is selected
 * (device explorer, identity explorer, incidents, evidence vault).
 */
public class SidePanel extends GlassCard {

    private final VBox body = new VBox(12);
    private final javafx.scene.control.Label title = Ui.cardTitle("");
    private final javafx.scene.control.Label caption = Ui.caption("");

    public SidePanel(String emptyHint) {
        super(12);
        getChildren().addAll(Ui.col(2, title, caption), body);
        showEmpty(emptyHint);
    }

    /** Resets the panel to its "nothing selected yet" state. */
    public final void showEmpty(String hint) {
        title.setText("Details");
        caption.setText(hint);
        body.getChildren().setAll(Ui.wrapped(hint, 320, "small", "t-muted"));
    }

    /** Fills the panel and plays the slide-in. */
    public void show(String heading, String sub, Node... content) {
        title.setText(heading);
        caption.setText(sub == null ? "" : sub);
        body.getChildren().setAll(content);
        Motion.slideInFromRight(this);
    }

    public static Node closeButton(Runnable onClose) {
        var button = Ui.iconButton(Icons.icon(Icons.CLOSE, 14, Theme.FAINT), "Close panel");
        button.setOnAction(e -> onClose.run());
        return button;
    }
}
