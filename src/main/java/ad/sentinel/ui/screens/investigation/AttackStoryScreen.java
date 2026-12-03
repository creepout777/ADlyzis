package ad.sentinel.ui.screens.investigation;

import ad.sentinel.model.Incident;
import ad.sentinel.service.Services;
import ad.sentinel.ui.Motion;
import ad.sentinel.ui.Theme;
import ad.sentinel.ui.components.Chip;
import ad.sentinel.ui.components.FlexRow;
import ad.sentinel.ui.components.GlassCard;
import ad.sentinel.ui.components.Toggle;
import ad.sentinel.ui.components.Ui;
import ad.sentinel.ui.shell.Navigator;
import ad.sentinel.ui.shell.Route;
import ad.sentinel.ui.shell.Screen;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Line;

import java.util.ArrayList;
import java.util.List;

/**
 * Attack Story Reconstruction, from
 * {@code mockups/S-Attack-Story-Reconstruction.dc.html}. The observed story
 * holds only events seen in Wazuh; the possible story is the theoretical
 * continuation, and is drawn amber and dashed to say so.
 */
public class AttackStoryScreen extends Screen {

    private static final String INCIDENT = "INC-2026-0017";

    private final Incident incident = Services.incidents().incident(INCIDENT);
    private final VBox storyBody = new VBox(0);
    private boolean observed = true;

    @Override
    public Route route() {
        return Route.ATTACK_STORY_RECONSTRUCTION;
    }

    @Override
    protected String pageTitle() {
        return "Attack Story · " + INCIDENT;
    }

    @Override
    protected String pageSubtitle() {
        return "Identity compromise investigation · " + incident.account()
                + " · " + incident.severity() + " severity";
    }

    @Override
    protected Node[] actions() {
        return new Node[]{
                Toggle.segmented(new String[]{"Observed story", "Possible story"}, 0, index -> {
                    observed = index == 0;
                    fillStory();
                }),
                Ui.quiet("Add note"),
                Ui.action("Response actions")};
    }

    @Override
    protected List<Node> rows() {
        List<Node> rows = new ArrayList<>();
        rows.add(Ui.wrapped("Multiple correlated signals require investigation. "
                + "Compromise is not yet confirmed.", 1200, "banner"));
        rows.add(row(storyCard(), rightColumn()));
        return rows;
    }

    /* ----------------------------------------------------------- story ---- */

    private GlassCard storyCard() {
        fillStory();
        GlassCard card = new GlassCard(14);
        card.getChildren().addAll(
                Ui.cardHeader("Observed story", "only events actually seen in Wazuh", null),
                storyBody);
        card.flex(2, 560);
        return card;
    }

    private void fillStory() {
        List<String[]> steps = observed
                ? Services.incidents().story(INCIDENT)
                : Services.incidents().possibleStory(INCIDENT);

        storyBody.getChildren().clear();
        for (int i = 0; i < steps.size(); i++) {
            storyBody.getChildren().add(step(steps.get(i), i == steps.size() - 1));
        }
        Motion.enterChildren(storyBody, 0);
    }

    private Node step(String[] step, boolean last) {
        Color color = observed ? Theme.RED : Theme.AMBER_DEEP;

        VBox rail = new VBox();
        rail.setAlignment(javafx.geometry.Pos.TOP_CENTER);
        rail.setMinWidth(20);
        Circle dot = new Circle(5, color);
        dot.setStroke(Color.WHITE);
        dot.setStrokeWidth(2);
        rail.getChildren().add(dot);
        if (!last) {
            Line line = new Line(0, 0, 0, 58);
            line.setStroke(Theme.BORDER_2);
            line.setStrokeWidth(2);
            if (!observed) {
                line.getStrokeDashArray().setAll(4.0, 6.0);
            }
            rail.getChildren().add(line);
        }

        HBox head = Ui.row(10,
                Ui.mono(step[0], "small", "t-faint"),
                Ui.lbl(step[1], "small-bold"),
                Ui.grow(),
                Chip.violet(step[2]),
                "theoretical".equals(step[3])
                        ? Chip.amber("theoretical")
                        : Chip.grey("Confidence " + step[3]));

        VBox body = Ui.col(4, head, Ui.wrapped(step[4], 520, "small", "t-muted"),
                Ui.mono(step[5], "tiny", "t-faint"));
        body.setPadding(new javafx.geometry.Insets(0, 0, 14, 0));

        HBox row = Ui.rowTop(12, rail, body);
        javafx.scene.layout.HBox.setHgrow(body, javafx.scene.layout.Priority.ALWAYS);
        return row;
    }

    /* ------------------------------------------------------------ side ---- */

    private VBox rightColumn() {
        VBox column = Ui.col(18, evidenceCard(), relatedCard(), actionsCard());
        FlexRow.setFlex(column, 1, 320);
        return column;
    }

    private GlassCard evidenceCard() {
        Button open = Ui.ghost("Open in Evidence Vault →");
        open.setOnAction(e -> Navigator.open(Route.EVIDENCE_VAULT));
        return GlassCard.titled("Evidence", null,
                Ui.specRow("Wazuh alerts", "11"),
                Ui.specRow("Raw Windows events", "64"),
                Ui.specRow("Graph snapshot", "3 Dec 06:00"),
                open);
    }

    private GlassCard relatedCard() {
        GlassCard card = GlassCard.titled("Related", null);
        for (String[] object : Services.incidents().relatedObjects(INCIDENT)) {
            HBox row = Ui.row(10, Ui.initials(object[0], Theme.GREY_MID, object.length > 1 ? object[1] : null),
                    Ui.col(2, Ui.lbl(object[1], "small", "t-blue"), Ui.caption(object[2])));
            row.getStyleClass().add("stream-row");
            card.getChildren().add(row);
        }
        return card;
    }

    private GlassCard actionsCard() {
        GlassCard card = GlassCard.titled("Response actions", "need human approval");
        for (String action : Services.incidents().responseActions(INCIDENT)) {
            Button button = Ui.quiet(action);
            button.setMaxWidth(Double.MAX_VALUE);
            card.getChildren().add(button);
        }
        return card;
    }
}
