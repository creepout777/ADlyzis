package ad.sentinel.ui.screens.detection;

import ad.sentinel.model.Rule;
import ad.sentinel.service.Services;
import ad.sentinel.service.mock.Lab;
import ad.sentinel.ui.Theme;
import ad.sentinel.ui.components.Chip;
import ad.sentinel.ui.components.DataTable;
import ad.sentinel.ui.components.FlexRow;
import ad.sentinel.ui.components.GlassCard;
import ad.sentinel.ui.components.Kpi;
import ad.sentinel.ui.components.Toggle;
import ad.sentinel.ui.components.Ui;
import ad.sentinel.ui.shell.Route;
import ad.sentinel.ui.shell.Screen;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

import java.util.List;

/** Detection Engine, from {@code mockups/S-Detection-Engine.dc.html}. */
public class DetectionEngineScreen extends Screen {

    private final Label ruleTitle = Ui.cardTitle("");
    private final Label ruleXml = Ui.wrapped("", 420, "code-block");

    @Override
    public Route route() {
        return Route.DETECTION_ENGINE;
    }

    @Override
    protected String pageTitle() {
        return "Detection Engine";
    }

    @Override
    protected String pageSubtitle() {
        return "Two detectors side by side: a model trained on per-account, "
                + "per-hour features, and Wazuh rules.";
    }

    @Override
    protected Node[] actions() {
        return new Node[]{
                Toggle.segmented(new String[]{"Model vs rules", "Wazuh rules", "Model"}, 0, i -> { }),
                Ui.quiet("Export events"),
                Ui.action("Retrain model")};
    }

    @Override
    protected List<Node> rows() {
        return List.of(kpis(), row(comparisonCard(), featuresCard()),
                row(rulesCard(), ruleDetailCard()));
    }

    private Node kpis() {
        FlexRow row = new FlexRow(18, 18);
        row.add(Kpi.text("Model F1 score", null, String.format("%.2f", Lab.MODEL_F1),
                Ui.caption("test set · S5–S6 data"), Theme.GREEN_TEXT), 1, 188);
        row.add(Kpi.text("Rules F1 score", null, String.format("%.2f", Lab.RULES_F1),
                Ui.caption("same test set"), Theme.AMBER_TEXT), 1, 188);
        row.add(Kpi.text("Training windows", null, "6 912",
                Ui.caption("account × hour"), Theme.TEXT), 1, 188);
        row.add(Kpi.text("Labeled attack windows", null, "27",
                Ui.caption("from noted attack times"), Theme.TEXT), 1, 188);
        return row;
    }

    private GlassCard comparisonCard() {
        DataTable table = new DataTable(
                new String[]{"Attack (from Kali)", "Time", "Wazuh rules", "Model"},
                new double[]{0.36, 0.18, 0.23, 0.23});
        for (String[] attack : Services.detection().engineComparison()) {
            table.row(Ui.bold(attack[0]),
                    Ui.mono(attack[1].substring(0, 5), "small"),
                    verdict(attack[2]),
                    verdict(attack[3]));
        }
        GlassCard card = GlassCard.titled("Who caught what", "same attacks, two detectors", table);
        card.flex(2, 560);
        return card;
    }

    private Node verdict(String yesNo) {
        boolean caught = "yes".equals(yesNo);
        return Chip.badge(caught ? "Detected" : "Missed",
                caught ? Chip.Tone.GREEN : Chip.Tone.RED);
    }

    private GlassCard featuresCard() {
        FlexRow chips = new FlexRow(8, 8);
        for (String feature : Services.detection().featureNames()) {
            chips.add(Chip.grey(feature), 0, 0);
        }
        GlassCard card = GlassCard.titled("Features per account per hour", null, chips);
        for (String[] fact : Services.detection().modelFacts()) {
            card.getChildren().add(Ui.specRow(fact[0], fact[1]));
        }
        card.flex(1, 340);
        return card;
    }

    private GlassCard rulesCard() {
        DataTable table = new DataTable(
                new String[]{"Rule ID", "Rule", "Event", "Level", "MITRE"},
                new double[]{0.14, 0.42, 0.12, 0.12, 0.2});
        for (Rule rule : Services.detection().rules()) {
            table.row(clicked -> showRule(rule),
                    Ui.mono(rule.id(), "small"),
                    Ui.bold(rule.title()),
                    Ui.mono(eventId(rule), "small"),
                    Chip.badge("L" + rule.level(),
                            Integer.parseInt(rule.level()) >= 10 ? Chip.Tone.RED
                                    : Integer.parseInt(rule.level()) >= 7 ? Chip.Tone.AMBER
                                    : Chip.Tone.GREY),
                    Chip.violet(rule.technique()));
        }
        GlassCard card = GlassCard.titled("Custom Wazuh rules",
                "local_rules.xml · IDs 100100+", table);
        card.flex(2, 560);
        return card;
    }

    /** The windows event id a rule keys on, taken from its condition. */
    private String eventId(Rule rule) {
        String condition = rule.condition();
        for (String token : condition.split("[ ·]")) {
            if (token.length() == 4 && token.chars().allMatch(Character::isDigit)) {
                return token;
            }
        }
        return "sysmon";
    }

    private GlassCard ruleDetailCard() {
        showRule(Services.detection().rules().stream()
                .filter(rule -> "100102".equals(rule.id()))
                .findFirst()
                .orElse(Services.detection().rules().get(0)));

        VBox buttons = Ui.col(8, Ui.row(8, Ui.quiet("Test on S5–S6 events"), Ui.quiet("Edit")));
        GlassCard card = new GlassCard(12);
        card.getChildren().addAll(ruleTitle, ruleXml, buttons);
        card.flex(1, 360);
        return card;
    }

    private void showRule(Rule rule) {
        ruleTitle.setText("Rule " + rule.id() + " · " + rule.title());
        ruleXml.setText("""
                <group name="sentinel,%s,">
                  <rule id="%s" level="%s">
                    <if_group>windows</if_group>
                    <field name="win.system.eventID">^%s$</field>
                    <description>%s</description>
                    <mitre><id>%s</id></mitre>
                  </rule>
                </group>"""
                .formatted(rule.technique().toLowerCase().replace('.', '_'),
                        rule.id(), rule.level(), eventId(rule),
                        rule.description(), rule.technique()));
    }
}
