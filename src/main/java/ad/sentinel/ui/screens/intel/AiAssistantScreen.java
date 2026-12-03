package ad.sentinel.ui.screens.intel;

import ad.sentinel.model.ChatTurn;
import ad.sentinel.service.Services;
import ad.sentinel.ui.Motion;
import ad.sentinel.ui.Theme;
import ad.sentinel.ui.components.Chip;
import ad.sentinel.ui.components.FlexRow;
import ad.sentinel.ui.components.GlassCard;
import ad.sentinel.ui.components.Ui;
import ad.sentinel.ui.shell.Route;
import ad.sentinel.ui.shell.Screen;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.scene.control.TitledPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.util.List;

/** AI Investigation Assistant, from {@code mockups/S-AI-Investigation-Assistant.dc.html}. */
public class AiAssistantScreen extends Screen {

    private static final String QUERY =
            "rule.groups: windows AND data.win.eventdata.targetUserName: john.doe\n"
                    + "  AND @timestamp >= now-24h";

    private final VBox conversation = new VBox(14);
    private final TextField prompt = new TextField();

    @Override
    public Route route() {
        return Route.AI_INVESTIGATION_ASSISTANT;
    }

    @Override
    protected String pageTitle() {
        return "AI Investigation Assistant";
    }

    @Override
    protected String pageSubtitle() {
        return "Answers from your own AD graph and Wazuh data, with sources. "
                + "Sensitive actions always need approval.";
    }

    @Override
    protected Node[] actions() {
        return new Node[]{Ui.action("New conversation")};
    }

    @Override
    protected List<Node> rows() {
        return List.of(row(chatCard(), rightColumn()));
    }

    /* ------------------------------------------------------------ chat ---- */

    private GlassCard chatCard() {
        for (ChatTurn turn : Services.intel().transcript()) {
            conversation.getChildren().add(bubble(turn));
        }
        conversation.getChildren().add(approvalCard());

        GlassCard card = new GlassCard(14);
        card.getChildren().addAll(conversation, composer());
        card.flex(2, 620);
        return card;
    }

    private Node bubble(ChatTurn turn) {
        boolean user = "user".equals(turn.role());
        VBox bubble = Ui.col(8, Ui.wrapped(turn.text(), 560, "small"));
        bubble.getStyleClass().add(user ? "bubble-user" : "bubble-assistant");
        bubble.setPadding(new javafx.geometry.Insets(12, 14, 12, 14));

        if (turn.citations().length > 0) {
            FlexRow citations = new FlexRow(8, 8);
            for (String citation : turn.citations()) {
                citations.add(citation.startsWith("P-") || citation.startsWith("Rule")
                        ? Chip.violet(citation) : Chip.blue(citation), 0, 0);
            }
            bubble.getChildren().add(citations);
        }

        if (!user && turn == Services.intel().transcript().get(1)) {
            bubble.getChildren().add(queryDisclosure());
        }

        HBox row = new HBox(bubble);
        row.setAlignment(user ? javafx.geometry.Pos.CENTER_RIGHT : javafx.geometry.Pos.CENTER_LEFT);
        return row;
    }

    /** The "Show the query I ran" disclosure from the mockup. */
    private Node queryDisclosure() {
        TitledPane pane = new TitledPane("Show the query I ran",
                Ui.wrapped(QUERY, 520, "code-block"));
        pane.setExpanded(false);
        pane.getStyleClass().add("quiet-disclosure");
        return pane;
    }

    private Node approvalCard() {
        String[] action = Services.intel().suggestedAction();
        VBox card = Ui.col(10,
                Ui.lbl(action[0], "small-bold", "t-amber"),
                Ui.wrapped(action[1], 520, "small"),
                Ui.row(8, Ui.action("Approve"), Ui.quiet("Reject"), Ui.quiet("Simulate first")));
        card.getStyleClass().add("banner");
        return card;
    }

    private Node composer() {
        prompt.setPromptText("Ask about an identity, a path or an incident…");
        prompt.getStyleClass().add("field");
        HBox.setHgrow(prompt, Priority.ALWAYS);

        Button ask = Ui.action("Ask");
        ask.setOnAction(e -> ask());
        prompt.setOnAction(e -> ask());
        return Ui.row(10, prompt, ask);
    }

    /**
     * Frontend only: the assistant has no backend, so a question is echoed with
     * the one answer the mock data holds for it.
     */
    private void ask() {
        String question = prompt.getText() == null ? "" : prompt.getText().trim();
        if (question.isEmpty()) {
            return;
        }
        prompt.clear();
        Node asked = bubble(new ChatTurn("user", question, new String[]{}));
        Node answer = bubble(new ChatTurn("assistant",
                "This build has no backend, so I can only answer from the mock dataset: "
                        + "john.doe scores 82, P-01 is the top critical path, and the model "
                        + "caught the 02:13 logon that the rules missed.",
                new String[]{"graph snapshot 3 Dec 06:00"}));
        conversation.getChildren().addAll(asked, answer);
        Motion.enter(asked, 0);
        Motion.enter(answer, 1);
    }

    /* ------------------------------------------------------------ side ---- */

    private VBox rightColumn() {
        GlassCard suggestions = GlassCard.titled("Try asking", null);
        for (String question : Services.intel().suggestedQuestions()) {
            Button button = Ui.quiet(question);
            button.setMaxWidth(Double.MAX_VALUE);
            button.setWrapText(true);
            button.setOnAction(e -> {
                prompt.setText(question);
                ask();
            });
            suggestions.getChildren().add(button);
        }

        GlassCard guardrails = GlassCard.titled("Guardrails", null);
        for (String[] rule : Services.intel().guardrails()) {
            guardrails.getChildren().add(Ui.specRow(rule[0], rule[1]));
        }

        VBox column = Ui.col(18, suggestions, guardrails);
        FlexRow.setFlex(column, 1, 320);
        return column;
    }
}
