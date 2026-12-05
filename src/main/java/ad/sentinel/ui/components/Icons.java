package ad.sentinel.ui.components;

import ad.sentinel.ui.Theme;
import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.paint.Color;
import javafx.scene.shape.SVGPath;
import javafx.scene.shape.StrokeLineCap;
import javafx.scene.shape.StrokeLineJoin;

/**
 * Line icons as {@code SVGPath}, with the path data taken from the mockups so the
 * shapes are identical to the design (24 x 24 viewBox, stroked, no fill).
 */
public final class Icons {

    private Icons() {
    }

    /* sidebar group icons, straight from Frost-Command.dc.html */
    public static final String CMD = "M4 4h7v7H4zM13 4h7v7h-7zM4 13h7v7H4zM13 13h7v7h-7z";
    public static final String DISCOVERY =
            "M12 3a9 9 0 1 0 0 18a9 9 0 1 0 0-18M3 12h18M12 3c3 3 3 15 0 18M12 3c-3 3-3 15 0 18";
    public static final String DETECTION = "M3 12a9 9 0 1 0 18 0a9 9 0 1 0-18 0M12 12l6-5M12 7a5 5 0 1 0 5 5";
    public static final String EXPOSURE =
            "M6 4a2 2 0 1 0 0 4a2 2 0 1 0 0-4M18 16a2 2 0 1 0 0 4a2 2 0 1 0 0-4M8 6h5a3 3 0 0 1 0 6h-2a3 3 0 0 0 0 6h5";
    public static final String INVESTIGATION = "M11 4a7 7 0 1 0 0 14a7 7 0 1 0 0-14M16 16l5 5";
    public static final String INTELLIGENCE =
            "M12 3v4M12 17v4M3 12h4M17 12h4M12 8l1.5 2.5L16 12l-2.5 1.5L12 16l-1.5-2.5L8 12l2.5-1.5z";
    public static final String LAB = "M9 3h6M10 3v6l-5 9a2 2 0 0 0 2 3h10a2 2 0 0 0 2-3l-5-9V3";
    public static final String MANAGEMENT = "M4 6h10M18 6h2M4 12h4M12 12h8M4 18h12M14 4v4M8 10v4M16 16v4";

    /* shell + screen icons */
    public static final String SEARCH = "M11 4a7 7 0 1 0 0 14a7 7 0 1 0 0-14M20 20l-3.5-3.5";
    public static final String CHEVRON_DOWN = "M7 10l5 5 5-5";
    public static final String CHEVRON_RIGHT = "M10 7l5 5-5 5";
    public static final String BELL = "M6 9a6 6 0 0 1 12 0c0 6 2.5 8 2.5 8h-17S6 15 6 9M10 20a2 2 0 0 0 4 0";
    public static final String EYE = "M2 12s3.5-7 10-7 10 7 10 7-3.5 7-10 7S2 12 2 12ZM12 9a3 3 0 1 0 0 6a3 3 0 1 0 0-6";
    public static final String EYE_OFF = "M3 3l18 18M10.6 10.6A3 3 0 0 0 12 15a3 3 0 0 0 2.4-1.2"
            + "M6.7 6.8C4 8.5 2 12 2 12s3.5 7 10 7c2 0 3.7-.5 5.1-1.3M21.9 12.6C21.1 11 17.9 5 12 5c-.6 0-1.2 0-1.7.2";
    public static final String BUILDING = "M4 3h16v18H4zM8 7h2M14 7h2M8 11h2M14 11h2M10 21v-4h4v4";
    public static final String KEY = "M15 7a4 4 0 1 0-3.5 6L5 19.5V21h2v-2h2v-2l2.5-2.5A4 4 0 0 0 15 7";
    public static final String SHIELD = "M12 3l8 3v6c0 5-3.5 8-8 9-4.5-1-8-4-8-9V6z";
    public static final String ALERT = "M12 4l9 16H3zM12 10v5M12 17.5v.5";
    public static final String CLOCK = "M12 3a9 9 0 1 0 0 18a9 9 0 1 0 0-18M12 7v5l3.5 2";
    public static final String USER = "M12 4a4 4 0 1 0 0 8a4 4 0 1 0 0-8M4 21c1.5-4.5 4.5-6.5 8-6.5s6.5 2 8 6.5";
    public static final String MONITOR = "M3 5h18v11H3zM9 20h6M12 16v4";
    public static final String DATABASE = "M12 3c4.5 0 8 1.2 8 2.7S16.5 8.5 12 8.5 4 7.2 4 5.7 7.5 3 12 3"
            + "M4 5.7v12.6C4 19.8 7.5 21 12 21s8-1.2 8-2.7V5.7";
    public static final String FILE = "M6 3h8l4 4v14H6zM14 3v4h4";
    public static final String DOWNLOAD = "M12 4v11M8 11l4 4 4-4M5 20h14";
    public static final String PLAY = "M8 5l11 7-11 7z";
    public static final String REFRESH = "M20 12a8 8 0 1 1-2.3-5.6M20 4v4h-4";
    public static final String CHECK = "M5 12.5l4.5 4.5L19 7";
    public static final String CLOSE = "M6 6l12 12M18 6L6 18";
    public static final String PLUS = "M12 5v14M5 12h14";
    public static final String FILTER = "M3 5h18l-7 8v6l-4-2v-4z";
    public static final String SEND = "M4 12l16-8-6 16-2.5-6z";
    public static final String SPARK = "M12 3v4M12 17v4M3 12h4M17 12h4M12 8l1.5 2.5L16 12l-2.5 1.5L12 16l-1.5-2.5L8 12l2.5-1.5z";
    public static final String LOCK = "M6 11h12v9H6zM9 11V8a3 3 0 0 1 6 0v3";
    public static final String GRAPH = "M5 19V5M5 19h14M8 16l3-5 3 3 4-7";
    /* ---- Active Directory object glyphs, used for graph nodes ---- */

    /** A security or distribution group: two people. */
    public static final String USERS = "M8 11a3.5 3.5 0 1 0 0-7a3.5 3.5 0 1 0 0 7"
            + "M2 20c1-3.2 3.2-4.9 6-4.9s5 1.7 6 4.9M16 5.6a3 3 0 0 1 0 6M17 15.5c2 .6 3.4 2.1 4 4.5";
    /** A domain controller or member server: a rack. */
    public static final String SERVER = "M4 4h16v6H4zM4 14h16v6H4zM7 7h1.6M7 17h1.6";
    /** The domain itself. */
    public static final String DOMAIN = "M12 3a9 9 0 1 0 0 18a9 9 0 1 0 0-18M3 12h18"
            + "M12 3c2.6 2.6 2.6 15.4 0 18M12 3c-2.6 2.6-2.6 15.4 0 18";
    /** An organizational unit. */
    public static final String OU = "M3 7h6l2 2h10v10H3z";

    /** Heartbeat line, for live activity. */
    public static final String PULSE = "M3 12h4l3-7 4 14 3-7h4";
    /** A hub with two spokes, for relationships. */
    public static final String NETWORK = "M12 4a2 2 0 1 0 0 4a2 2 0 1 0 0-4M5 16a2 2 0 1 0 0 4a2 2 0 1 0 0-4"
            + "M19 16a2 2 0 1 0 0 4a2 2 0 1 0 0-4M12 8v4M12 12l-6 4M12 12l6 4";

    /** Question mark in a circle, for help. */
    public static final String HELP = "M12 3a9 9 0 1 0 0 18a9 9 0 1 0 0-18M9.5 9.5a2.5 2.5 0 1 1 3.5 2.3"
            + "c-.6.3-1 .9-1 1.6v.6M12 17v.01";

    public static final String TARGET = "M12 3a9 9 0 1 0 0 18a9 9 0 1 0 0-18M12 8a4 4 0 1 0 0 8a4 4 0 1 0 0-8M12 11.5a.5.5 0 1 0 0 1a.5.5 0 1 0 0-1";

    /** A stroked line icon at the given size and colour. */
    public static Node icon(String pathData, double size, Color stroke, double strokeWidth) {
        SVGPath p = new SVGPath();
        p.setContent(pathData);
        p.setFill(Color.TRANSPARENT);
        p.setStroke(stroke);
        p.setStrokeWidth(strokeWidth);
        p.setStrokeLineCap(StrokeLineCap.ROUND);
        p.setStrokeLineJoin(StrokeLineJoin.ROUND);
        double scale = size / 24.0;
        p.setScaleX(scale);
        p.setScaleY(scale);
        return new Group(p);
    }

    public static Node icon(String pathData, double size, Color stroke) {
        return icon(pathData, size, stroke, 1.9);
    }

    public static Node icon(String pathData, double size) {
        return icon(pathData, size, Theme.TEXT, 1.9);
    }

    /** A filled glyph (used for the solid play triangle and the logo mark). */
    public static Node filled(String pathData, double size, Color fill) {
        SVGPath p = new SVGPath();
        p.setContent(pathData);
        p.setFill(fill);
        double scale = size / 24.0;
        p.setScaleX(scale);
        p.setScaleY(scale);
        return new Group(p);
    }
}
