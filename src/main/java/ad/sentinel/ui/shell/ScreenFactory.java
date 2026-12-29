package ad.sentinel.ui.shell;

import ad.sentinel.service.WazuhAlertFeed;
import ad.sentinel.ui.screens.command.CommandCenterScreen;
import ad.sentinel.ui.screens.command.LiveThreatMonitorScreen;
import ad.sentinel.ui.screens.detection.BehaviorAnalyticsScreen;
import ad.sentinel.ui.screens.detection.DetectionEngineScreen;
import ad.sentinel.ui.screens.discovery.AdUniverseScreen;
import ad.sentinel.ui.screens.discovery.DeviceExplorerScreen;
import ad.sentinel.ui.screens.discovery.RelationshipExplorerScreen;
import ad.sentinel.ui.screens.exposure.AttackPathIntelligenceScreen;
import ad.sentinel.ui.screens.exposure.BlastRadiusSimulatorScreen;
import ad.sentinel.ui.screens.exposure.AttackSurfaceExplorerScreen;
import ad.sentinel.ui.screens.exposure.PrivilegeMonitoringScreen;
import ad.sentinel.ui.screens.exposure.TemporalGraphScreen;
import ad.sentinel.ui.screens.investigation.CredentialThreatsScreen;
import ad.sentinel.ui.screens.investigation.IdentityExplorerScreen;
import ad.sentinel.ui.screens.investigation.AttackStoryScreen;
import ad.sentinel.ui.screens.investigation.EvidenceVaultScreen;
import ad.sentinel.ui.screens.investigation.ForensicTimelineScreen;
import ad.sentinel.ui.screens.investigation.IncidentsScreen;
import ad.sentinel.ui.screens.intel.AiAssistantScreen;
import ad.sentinel.ui.screens.intel.DetectionCoverageScreen;
import ad.sentinel.ui.screens.intel.MitreAttackExplorerScreen;
import ad.sentinel.ui.screens.intel.ThreatIntelligenceScreen;
import ad.sentinel.ui.screens.lab.AttackSimulationScreen;
import ad.sentinel.ui.screens.lab.IdentityDeceptionLabScreen;
import ad.sentinel.ui.screens.lab.PrivilegeDriftObservatoryScreen;
import ad.sentinel.ui.screens.management.DataSourcesScreen;
import ad.sentinel.ui.screens.management.ReportsScreen;
import ad.sentinel.ui.screens.management.SensorManagementScreen;
import ad.sentinel.ui.screens.management.SettingsRbacScreen;

import java.util.function.Supplier;

/** Maps a route to its screen. The only place that knows about screen classes. */
public final class ScreenFactory {

    private ScreenFactory() {
    }

    public static Screen create(Route route, Supplier<WazuhAlertFeed> feed, Runnable onSessionEnded) {
        return switch (route) {
            case COMMAND_CENTER -> new CommandCenterScreen();
            case LIVE_THREAT_MONITOR -> new LiveThreatMonitorScreen(feed, onSessionEnded);
            case AD_UNIVERSE -> new AdUniverseScreen();
            case RELATIONSHIP_EXPLORER -> new RelationshipExplorerScreen();
            case DEVICE_EXPLORER -> new DeviceExplorerScreen();
            case DETECTION_ENGINE -> new DetectionEngineScreen();
            case BEHAVIOR_ANALYTICS -> new BehaviorAnalyticsScreen();
            case ATTACK_PATH_INTELLIGENCE -> new AttackPathIntelligenceScreen();
            case TEMPORAL_GRAPH -> new TemporalGraphScreen();
            case PRIVILEGE_MONITORING -> new PrivilegeMonitoringScreen();
            case ATTACK_SURFACE_EXPLORER -> new AttackSurfaceExplorerScreen();
            case CREDENTIAL_THREATS -> new CredentialThreatsScreen();
            case IDENTITY_EXPLORER -> new IdentityExplorerScreen();
            case INCIDENTS -> new IncidentsScreen();
            case BLAST_RADIUS_SIMULATOR -> new BlastRadiusSimulatorScreen();
            case PRIVILEGE_DRIFT_OBSERVATORY -> new PrivilegeDriftObservatoryScreen();
            case MITRE_ATTACK_EXPLORER -> new MitreAttackExplorerScreen();
            case DETECTION_COVERAGE -> new DetectionCoverageScreen();
            case FORENSIC_TIMELINE -> new ForensicTimelineScreen();
            case ATTACK_STORY_RECONSTRUCTION -> new AttackStoryScreen();
            case EVIDENCE_VAULT -> new EvidenceVaultScreen();
            case AI_INVESTIGATION_ASSISTANT -> new AiAssistantScreen();
            case REPORTS -> new ReportsScreen();
            case THREAT_INTELLIGENCE -> new ThreatIntelligenceScreen();
            case IDENTITY_DECEPTION_LAB -> new IdentityDeceptionLabScreen();
            case ATTACK_SIMULATION -> new AttackSimulationScreen();
            case DATA_SOURCES -> new DataSourcesScreen();
            case SENSOR_MANAGEMENT -> new SensorManagementScreen();
            case SETTINGS_RBAC -> new SettingsRbacScreen();
            case SIGN_IN, LOADING -> new PlaceholderScreen(route);
        };
    }
}
