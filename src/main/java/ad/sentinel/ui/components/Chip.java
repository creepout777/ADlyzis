package ad.sentinel.ui.components;

import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;

/** The six chip tones from the design system. */
public final class Chip {

    public enum Tone {
        RED("chip-red"), AMBER("chip-amber"), GREEN("chip-green"),
        BLUE("chip-blue"), VIOLET("chip-violet"), GREY("chip-grey");

        private final String styleClass;

        Tone(String styleClass) {
            this.styleClass = styleClass;
        }

        public String styleClass() {
            return styleClass;
        }
    }

    private Chip() {
    }

    public static Label of(String text, Tone tone) {
        Label l = new Label(text);
        l.getStyleClass().addAll("chip", tone.styleClass());
        l.setMaxWidth(Region.USE_PREF_SIZE);
        return l;
    }

    public static Label red(String text) {
        return of(text, Tone.RED);
    }

    public static Label amber(String text) {
        return of(text, Tone.AMBER);
    }

    public static Label green(String text) {
        return of(text, Tone.GREEN);
    }

    public static Label blue(String text) {
        return of(text, Tone.BLUE);
    }

    public static Label violet(String text) {
        return of(text, Tone.VIOLET);
    }

    public static Label grey(String text) {
        return of(text, Tone.GREY);
    }

    /** Square-ish 8 px-radius badge, the "verified / to add / Connected" style. */
    public static Label badge(String text, Tone tone) {
        Label l = new Label(text);
        l.getStyleClass().addAll("badge", tone.styleClass());
        l.setMaxWidth(Region.USE_PREF_SIZE);
        return l;
    }

    /** Chip with a leading dot. */
    public static HBox dotted(String text, Tone tone, javafx.scene.paint.Color dot) {
        HBox box = new HBox(6, Ui.dot(dot, 3.5), new Label(text));
        box.setAlignment(Pos.CENTER_LEFT);
        box.getStyleClass().addAll("chip", tone.styleClass());
        box.setMaxWidth(Region.USE_PREF_SIZE);
        return box;
    }

    /** Chip with any leading node. */
    public static HBox withLeading(Node leading, String text, Tone tone) {
        HBox box = new HBox(6, leading, new Label(text));
        box.setAlignment(Pos.CENTER_LEFT);
        box.getStyleClass().addAll("chip", tone.styleClass());
        box.setMaxWidth(Region.USE_PREF_SIZE);
        return box;
    }

    /** Severity badge with its own word capitalised: High, Medium, Low. */
    public static Label forSeverityBadge(String severity) {
        return badge(Character.toUpperCase(severity.charAt(0)) + severity.substring(1),
                forSeverity(severity));
    }

    /** Tone for a severity word: critical/high &rarr; red, medium &rarr; amber, low &rarr; green. */
    public static Tone forSeverity(String severity) {
        return switch (severity.toLowerCase()) {
            case "critical", "high" -> Tone.RED;
            case "medium" -> Tone.AMBER;
            case "low", "info" -> Tone.GREEN;
            default -> Tone.GREY;
        };
    }
}
