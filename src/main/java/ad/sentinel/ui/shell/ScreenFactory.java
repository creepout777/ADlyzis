package ad.sentinel.ui.shell;

import ad.sentinel.ui.screens.command.LiveThreatMonitorScreen;
import ad.sentinel.ui.screens.detection.BehaviorAnalyticsScreen;
import ad.sentinel.ui.screens.detection.DetectionEngineScreen;
import ad.sentinel.ui.screens.discovery.AdUniverseScreen;
import ad.sentinel.ui.screens.discovery.DeviceExplorerScreen;
import ad.sentinel.ui.screens.discovery.RelationshipExplorerScreen;
import ad.sentinel.ui.screens.exposure.AttackPathIntelligenceScreen;
import ad.sentinel.ui.screens.exposure.AttackSurfaceExplorerScreen;
import ad.sentinel.ui.screens.exposure.PrivilegeMonitoringScreen;
import ad.sentinel.ui.screens.exposure.TemporalGraphScreen;
import ad.sentinel.ui.screens.lab.AttackSimulationScreen;
import ad.sentinel.ui.screens.management.DataSourcesScreen;
import ad.sentinel.ui.screens.management.SensorManagementScreen;
import ad.sentinel.ui.screens.management.SettingsRbacScreen;

/** Maps a route to its screen. The only place that knows about screen classes. */
public final class ScreenFactory {

    private ScreenFactory() {
    }

    public static Screen create(Route route) {
        return switch (route) {
            case LIVE_THREAT_MONITOR -> new LiveThreatMonitorScreen();
            case AD_UNIVERSE -> new AdUniverseScreen();
            case RELATIONSHIP_EXPLORER -> new RelationshipExplorerScreen();
            case DEVICE_EXPLORER -> new DeviceExplorerScreen();
            case DETECTION_ENGINE -> new DetectionEngineScreen();
            case BEHAVIOR_ANALYTICS -> new BehaviorAnalyticsScreen();
            case ATTACK_PATH_INTELLIGENCE -> new AttackPathIntelligenceScreen();
            case TEMPORAL_GRAPH -> new TemporalGraphScreen();
            case PRIVILEGE_MONITORING -> new PrivilegeMonitoringScreen();
            case ATTACK_SURFACE_EXPLORER -> new AttackSurfaceExplorerScreen();
            case ATTACK_SIMULATION -> new AttackSimulationScreen();
            case DATA_SOURCES -> new DataSourcesScreen();
            case SENSOR_MANAGEMENT -> new SensorManagementScreen();
            case SETTINGS_RBAC -> new SettingsRbacScreen();
            default -> new PlaceholderScreen(route);
        };
    }
}
