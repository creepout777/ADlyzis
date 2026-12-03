package ad.sentinel.ui.shell;

/** Maps a route to its screen. The only place that knows about screen classes. */
public final class ScreenFactory {

    private ScreenFactory() {
    }

    public static Screen create(Route route) {
        return new PlaceholderScreen(route);
    }
}
