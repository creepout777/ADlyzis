package ad.sentinel.ui.shell;

import ad.sentinel.ui.Motion;
import ad.sentinel.ui.components.FlexRow;
import ad.sentinel.ui.components.GlassCard;
import ad.sentinel.ui.components.Ui;
import javafx.application.Platform;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.util.ArrayList;
import java.util.List;

/**
 * Base for the 29 content screens: page title, subtitle and actions, then rows of
 * glass cards that wrap. Cards run the staggered entrance when the screen opens.
 */
public abstract class Screen {

    public abstract Route route();

    /** 26 px / 800 page title. */
    protected abstract String pageTitle();

    /** One line under the title. */
    protected abstract String pageSubtitle();

    /** Buttons on the right of the page header. */
    protected Node[] actions() {
        return new Node[0];
    }

    /** The rows of cards below the header. */
    protected abstract List<Node> rows();

    public final Node view() {
        VBox root = new VBox(18);
        root.getStyleClass().add("page");
        root.getChildren().add(header());
        root.getChildren().addAll(rows());
        Platform.runLater(() -> runEntrance(root));
        return root;
    }

    private Node header() {
        VBox text = Ui.col(4, Ui.lbl(pageTitle(), "page-title"),
                Ui.wrapped(pageSubtitle(), 760, "page-subtitle"));
        HBox row = Ui.row(12, text, Ui.grow());
        row.setAlignment(javafx.geometry.Pos.BOTTOM_LEFT);
        Node[] actions = actions();
        if (actions.length > 0) {
            HBox buttons = Ui.row(8, actions);
            /* An HBox fills its children to the row height, which stretched a
               segmented tab strip into a tall empty box next to the buttons. */
            buttons.setFillHeight(false);
            buttons.setMaxHeight(javafx.scene.layout.Region.USE_PREF_SIZE);
            buttons.setAlignment(javafx.geometry.Pos.BOTTOM_RIGHT);
            row.getChildren().add(buttons);
        }
        row.getStyleClass().add("page-header");
        return row;
    }

    private void runEntrance(Parent root) {
        List<Node> cards = new ArrayList<>();
        collect(root, cards);
        for (int i = 0; i < cards.size(); i++) {
            Motion.enter(cards.get(i), i);
        }
    }

    private void collect(Node node, List<Node> out) {
        if (node instanceof GlassCard) {
            out.add(node);
            return;
        }
        if (node.getStyleClass().contains("page-header")) {
            out.add(node);
            return;
        }
        if (node instanceof FlexRow row) {
            row.getChildrenUnmodifiable().forEach(child -> collect(child, out));
            return;
        }
        if (node instanceof Parent parent) {
            parent.getChildrenUnmodifiable().forEach(child -> collect(child, out));
        }
    }

    /** Helper: a wrapping row of cards with the standard 18 px gap. */
    protected static FlexRow row(Node... cards) {
        return FlexRow.of(18, cards);
    }
}
