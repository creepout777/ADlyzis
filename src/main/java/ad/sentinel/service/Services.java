package ad.sentinel.service;

import ad.sentinel.service.mock.MockAdGraphService;
import ad.sentinel.service.mock.MockAttackPathService;
import ad.sentinel.service.mock.MockDetectionService;
import ad.sentinel.service.mock.MockIncidentService;
import ad.sentinel.service.mock.MockIntelService;
import ad.sentinel.service.mock.MockReportService;
import ad.sentinel.service.mock.MockSettingsService;
import ad.sentinel.service.mock.MockSimulationService;
import ad.sentinel.service.mock.MockWazuhService;

/**
 * Service locator. Swapping these for real implementations is the only change a
 * backend needs: no screen talks to anything but these interfaces.
 */
public final class Services {

    private Services() {
    }

    private static final AdGraphService AD = new MockAdGraphService();
    private static final WazuhService WAZUH = new MockWazuhService();
    private static final DetectionService DETECTION = new MockDetectionService();
    private static final IncidentService INCIDENTS = new MockIncidentService();
    private static final AttackPathService PATHS = new MockAttackPathService();
    private static final SimulationService SIMULATION = new MockSimulationService();
    private static final IntelService INTEL = new MockIntelService();
    private static final ReportService REPORTS = new MockReportService();
    private static final SettingsService SETTINGS = new MockSettingsService();

    public static AdGraphService ad() {
        return AD;
    }

    public static WazuhService wazuh() {
        return WAZUH;
    }

    public static DetectionService detection() {
        return DETECTION;
    }

    public static IncidentService incidents() {
        return INCIDENTS;
    }

    public static AttackPathService paths() {
        return PATHS;
    }

    public static SimulationService simulation() {
        return SIMULATION;
    }

    public static IntelService intel() {
        return INTEL;
    }

    public static ReportService reports() {
        return REPORTS;
    }

    public static SettingsService settings() {
        return SETTINGS;
    }
}
