package ad.sentinel.ui;

import javafx.scene.paint.Color;
import javafx.scene.text.Font;

/**
 * "Frost Light" palette and font loading. The stylesheet in
 * {@code /ad/sentinel/sentinel.css} holds the same values as looked-up colors;
 * these constants are for shapes drawn in code (charts, graphs, paths).
 */
public final class Theme {

    private Theme() {
    }

    /* ---- surfaces ---- */
    public static final Color BG_1 = Color.web("#EAF1FF");
    public static final Color BG_2 = Color.web("#F1EEFF");
    public static final Color BG_3 = Color.web("#FCF1F7");
    public static final Color BLOB_BLUE = Color.web("#9DB8FF");
    public static final Color BLOB_VIOLET = Color.web("#CBB4FF");
    public static final Color BLOB_PINK = Color.web("#FFB9D6");
    public static final Color BLOB_CYAN = Color.web("#9FE3F0");
    public static final Color BLOB_AMBER = Color.web("#FFD9A0");
    public static final Color BLOB_GREEN = Color.web("#A8EBC8");
    public static final Color BLOB_RED = Color.web("#FFB3B8");
    public static final Color GRID_LINE = Color.rgb(70, 90, 170, 0.16);

    /* ---- text ---- */
    public static final Color TEXT = Color.web("#1F2440");
    public static final Color TEXT_SOFT = Color.web("#2C3252");
    public static final Color MUTED = Color.web("#3A4163");
    public static final Color FAINT = Color.web("#4A5175");

    /* ---- accents ---- */
    public static final Color PRIMARY = Color.web("#1565C0");
    public static final Color PRIMARY_INK = Color.web("#1557B8");
    public static final Color PRIMARY_DARK = Color.web("#0B3C86");
    public static final Color RED = Color.web("#D6264A");
    public static final Color RED_TEXT = Color.web("#B01C3B");
    public static final Color RED_DEEP = Color.web("#C41F42");
    public static final Color AMBER = Color.web("#B45F06");
    public static final Color AMBER_TEXT = Color.web("#8E4A04");
    public static final Color AMBER_DEEP = Color.web("#A35405");
    public static final Color GREEN = Color.web("#0E7C4E");
    public static final Color GREEN_TEXT = Color.web("#0B6B43");
    public static final Color VIOLET = Color.web("#6B4FD8");
    public static final Color TEAL = Color.web("#0E8A9A");
    public static final Color GREY_MID = Color.web("#8A90A8");
    public static final Color NAVY = Color.web("#141A3A");
    public static final Color BRAND_BLUE = Color.web("#2F5BEA");
    public static final Color BRAND_VIOLET = Color.web("#7A5AF8");
    public static final Color BRAND_DOT = Color.web("#FF4D6D");

    /* ---- lines ---- */
    public static final Color BORDER = Color.web("#E3E7F5");
    public static final Color BORDER_2 = Color.web("#DCE1F2");
    public static final Color TRACK = Color.web("#E6E9F5");
    public static final Color ROW_LINE = Color.rgb(31, 36, 64, 0.08);
    public static final Color WHITE = Color.WHITE;

    /** UI font family, or a system fallback when the bundled file is missing. */
    public static String uiFont = "Inter";
    /** Monospace family for IDs, times, event IDs and hashes. */
    public static String monoFont = "JetBrains Mono";

    private static final String[] UI_FACES = {
            "Inter-Regular", "Inter-Medium", "Inter-SemiBold",
            "Inter-Bold", "Inter-ExtraBold"
    };
    private static final String[] MONO_FACES = {
            "JetBrainsMono-Regular", "JetBrainsMono-Medium", "JetBrainsMono-SemiBold", "JetBrainsMono-Bold"
    };

    /** Loads the bundled OFL fonts. Call once, before the first scene is built. */
    public static void loadFonts() {
        String loadedUi = null;
        for (String face : UI_FACES) {
            Font f = load("/ad/sentinel/fonts/" + face + ".ttf");
            if (f != null && face.endsWith("Regular")) {
                loadedUi = f.getFamily();
            }
        }
        String loadedMono = null;
        for (String face : MONO_FACES) {
            Font f = load("/ad/sentinel/fonts/" + face + ".ttf");
            if (f != null && face.endsWith("Regular")) {
                loadedMono = f.getFamily();
            }
        }
        if (loadedUi != null) {
            uiFont = loadedUi;
        }
        if (loadedMono != null) {
            monoFont = loadedMono;
        }
    }

    private static Font load(String resource) {
        var in = Theme.class.getResourceAsStream(resource);
        if (in == null) {
            return null;
        }
        try (in) {
            return Font.loadFont(in, 13);
        } catch (Exception e) {
            return null;
        }
    }
}
