package ad.sentinel.ui.shell;

import ad.sentinel.ui.screens.management.DataSourcesScreen;
import ad.sentinel.ui.screens.management.SensorManagementScreen;

/** Maps a route to its screen. The only place that knows about screen classes. */
public final class ScreenFactory {

    private ScreenFactory() {
    }

    public static Screen create(Route route) {
        return switch (route) {
            case DATA_SOURCES -> new DataSourcesScreen();
            case SENSOR_MANAGEMENT -> new SensorManagementScreen();
            default -> new PlaceholderScreen(route);
        };
    }
}
