package ad.sentinel.ui.shell;

/** Every destination in the app: 29 screens plus sign-in and the loading screen. */
public enum Route {

    SIGN_IN(null, "Sign in", null),
    LOADING(null, "Loading", null),

    COMMAND_CENTER(NavGroup.COMMAND, "Command Center", "Command · Overview"),
    LIVE_THREAT_MONITOR(NavGroup.COMMAND, "Live Threat Monitor", null),

    AD_UNIVERSE(NavGroup.DISCOVERY, "AD Universe", null),
    IDENTITY_EXPLORER(NavGroup.DISCOVERY, "Identity Explorer", null),
    DEVICE_EXPLORER(NavGroup.DISCOVERY, "Device Explorer", null),
    RELATIONSHIP_EXPLORER(NavGroup.DISCOVERY, "Relationship Explorer", null),

    DETECTION_ENGINE(NavGroup.DETECTION, "Detection Engine", null),
    BEHAVIOR_ANALYTICS(NavGroup.DETECTION, "Behavior Analytics", null),
    CREDENTIAL_THREATS(NavGroup.DETECTION, "Credential Threats", null),
    PRIVILEGE_MONITORING(NavGroup.DETECTION, "Privilege Monitoring", null),

    ATTACK_PATH_INTELLIGENCE(NavGroup.EXPOSURE, "Attack Path Intelligence", null),
    BLAST_RADIUS_SIMULATOR(NavGroup.EXPOSURE, "Blast Radius Simulator", null),
    TEMPORAL_GRAPH(NavGroup.EXPOSURE, "Temporal Graph", null),
    ATTACK_SURFACE_EXPLORER(NavGroup.EXPOSURE, "Attack Surface Explorer", null),

    INCIDENTS(NavGroup.INVESTIGATION, "Incidents", null),
    ATTACK_STORY_RECONSTRUCTION(NavGroup.INVESTIGATION, "Attack Story Reconstruction", null),
    FORENSIC_TIMELINE(NavGroup.INVESTIGATION, "Forensic Timeline", null),
    EVIDENCE_VAULT(NavGroup.INVESTIGATION, "Evidence Vault", null),

    AI_INVESTIGATION_ASSISTANT(NavGroup.INTELLIGENCE, "AI Investigation Assistant", null),
    THREAT_INTELLIGENCE(NavGroup.INTELLIGENCE, "Threat Intelligence", null),
    MITRE_ATTACK_EXPLORER(NavGroup.INTELLIGENCE, "MITRE ATT&CK Explorer", null),
    DETECTION_COVERAGE(NavGroup.INTELLIGENCE, "Detection Coverage", null),

    ATTACK_SIMULATION(NavGroup.ADVANCED_LAB, "Attack Simulation", null),
    IDENTITY_DECEPTION_LAB(NavGroup.ADVANCED_LAB, "Identity Deception Lab", null),
    PRIVILEGE_DRIFT_OBSERVATORY(NavGroup.ADVANCED_LAB, "Privilege Drift Observatory", null),

    REPORTS(NavGroup.MANAGEMENT, "Reports", null),
    DATA_SOURCES(NavGroup.MANAGEMENT, "Data Sources", null),
    SENSOR_MANAGEMENT(NavGroup.MANAGEMENT, "Sensor Management", null),
    SETTINGS_RBAC(NavGroup.MANAGEMENT, "Settings & RBAC", null);

    private final NavGroup group;
    private final String title;
    private final String eyebrow;

    Route(NavGroup group, String title, String eyebrow) {
        this.group = group;
        this.title = title;
        this.eyebrow = eyebrow;
    }

    public NavGroup group() {
        return group;
    }

    public String title() {
        return title;
    }

    /** Breadcrumb shown above the title in the top bar. */
    public String eyebrow() {
        if (eyebrow != null) {
            return eyebrow;
        }
        return group == null ? "" : group.label();
    }

    /** True for the two screens shown outside the app shell. */
    public boolean outsideShell() {
        return group == null;
    }
}
