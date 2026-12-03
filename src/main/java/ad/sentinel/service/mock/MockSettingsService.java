package ad.sentinel.service.mock;

import ad.sentinel.model.SessionUser;
import ad.sentinel.service.SettingsService;

import java.util.List;

/** The signed-in analyst, console RBAC and preferences. */
public class MockSettingsService implements SettingsService {

    private static final SessionUser USER =
            new SessionUser("SOC Analyst", "LAB\\soc.analyst", "Tier 2", "Analyst");

    @Override
    public SessionUser currentUser() {
        return USER;
    }

    @Override
    public List<String[]> users() {
        return List.of(
                new String[]{"SOC Analyst", "LAB\\soc.analyst", "Analyst", "active"},
                new String[]{"SOC Lead", "LAB\\soc.lead", "Administrator", "active"},
                new String[]{"Audit read-only", "LAB\\audit.ro", "Auditor", "active"},
                new String[]{"Sentinel service", "LAB\\sentinel-ro", "Collector", "active"},
                new String[]{"Lab student", "LAB\\student01", "Viewer", "disabled"});
    }

    @Override
    public List<String[]> roles() {
        return List.of(
                new String[]{"Administrator", "1", "mapped to LAB\\Sentinel-Admins"},
                new String[]{"Analyst Tier 2", "1", "mapped to LAB\\Sentinel-Analysts-T2"},
                new String[]{"Analyst Tier 1", "2", "mapped to LAB\\Sentinel-Analysts-T1"},
                new String[]{"Auditor", "1", "mapped to LAB\\Sentinel-Auditors"});
    }

    @Override
    public List<String> permissionNames() {
        return List.of("View dashboards", "Investigate incidents", "Run simulations",
                "Approve response actions", "Manage data sources", "Manage users");
    }

    @Override
    public List<String[]> rolePermissionMatrix() {
        return List.of(
                new String[]{"Administrator", "yes", "yes", "yes", "yes", "yes", "yes"},
                new String[]{"Analyst Tier 2", "yes", "yes", "yes", "yes", "no", "no"},
                new String[]{"Analyst Tier 1", "yes", "yes", "no", "no", "no", "no"},
                new String[]{"Auditor", "yes", "no", "no", "no", "no", "no"});
    }

    @Override
    public List<String[]> general() {
        return List.of(
                new String[]{"Domain", "LAB.LOCAL"},
                new String[]{"Time zone", "UTC"},
                new String[]{"Data retention", "180 days"},
                new String[]{"Sign-in", "AD account + MFA"},
                new String[]{"Theme", "Frost Light"});
    }

    @Override
    public List<String[]> auditLog() {
        return List.of(
                new String[]{"12:38:02", "LAB\\soc.analyst", "updated incident", "INC-2026-0017"},
                new String[]{"11:48:20", "LAB\\soc.analyst", "closed incident", "INC-2026-0014"},
                new String[]{"11:10:44", "LAB\\soc.analyst", "generated report", "R-2026-020"},
                new String[]{"10:26:05", "LAB\\soc.lead", "contained incident", "INC-2026-0016"},
                new String[]{"10:24:40", "LAB\\soc.analyst", "sealed evidence", "EV-045"},
                new String[]{"09:02:11", "LAB\\sentinel-ro", "imported graph snapshot", "96 objects"},
                new String[]{"08:46:00", "LAB\\soc.analyst", "opened incident", "INC-2026-0017"});
    }

    @Override
    public List<String[]> preferences() {
        return List.of(
                new String[]{"Event retention", "30 days in the Wazuh indexer"},
                new String[]{"Graph snapshots", "hourly, kept 14 days"},
                new String[]{"Polling interval", "5 s"},
                new String[]{"Model retraining", "nightly 01:00 on the last 7 days"},
                new String[]{"Session timeout", "8 h with device trust"});
    }
}
