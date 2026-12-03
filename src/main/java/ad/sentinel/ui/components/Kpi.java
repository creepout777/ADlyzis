package ad.sentinel.ui.components;

import ad.sentinel.ui.Motion;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.paint.Color;

/** KPI tile: small label, optional trailing pill, big counted-up value, footer. */
public final class Kpi {

    private Kpi() {
    }

    public static GlassCard card(String label, String pill, double value, String valueSuffix, Node footer) {
        return card(label, pill, value, valueSuffix, 0, footer, null);
    }

    /**
     * @param decimals digits after the decimal point in the counted-up value
     * @param valueColor null for the default ink
     */
    public static GlassCard card(String label, String pill, double value, String valueSuffix,
                                 int decimals, Node footer, Color valueColor) {
        GlassCard card = new GlassCard(6);
        card.getStyleClass().remove("card-pad-lg");
        card.getStyleClass().add("kpi-pad");
        Label pillLabel = pill == null ? null : Ui.lbl(pill, "pill-counter");
        card.getChildren().add(pill == null
                ? Ui.row(8, Ui.lbl(label, "kpi-label"))
                : Ui.row(8, Ui.lbl(label, "kpi-label"), Ui.grow(), pillLabel));

        Label valueLabel = Ui.lbl("0", "kpi-value");
        if (valueColor != null) {
            valueLabel.setTextFill(valueColor);
        }
        card.getChildren().add(valueLabel);
        Motion.countUp(valueLabel, value, v -> format(v, decimals) + (valueSuffix == null ? "" : valueSuffix), 0.25);

        if (footer != null) {
            card.getChildren().add(footer);
        }
        return card;
    }

    /** KPI whose value is plain text (ratios like "4 / 4"). */
    public static GlassCard text(String label, String pill, String value, Node footer, Color valueColor) {
        GlassCard card = new GlassCard(6);
        card.getStyleClass().remove("card-pad-lg");
        card.getStyleClass().add("kpi-pad");
        card.getChildren().add(pill == null
                ? Ui.row(8, Ui.lbl(label, "kpi-label"))
                : Ui.row(8, Ui.lbl(label, "kpi-label"), Ui.grow(), Ui.lbl(pill, "pill-counter")));
        Label valueLabel = Ui.lbl(value, "kpi-value");
        if (valueColor != null) {
            valueLabel.setTextFill(valueColor);
        }
        card.getChildren().add(valueLabel);
        if (footer != null) {
            card.getChildren().add(footer);
        }
        return card;
    }

    private static String format(double v, int decimals) {
        if (decimals <= 0) {
            return String.valueOf(Math.round(v));
        }
        return String.format("%." + decimals + "f", v);
    }
}
