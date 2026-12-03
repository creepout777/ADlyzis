package ad.sentinel.service.mock;

import ad.sentinel.model.Report;
import ad.sentinel.service.ReportService;

import java.util.List;

/** Reports generated from the lab data. */
public class MockReportService implements ReportService {

    private static final List<Report> REPORTS = List.of(
            new Report("R-2026-021", "Daily SOC summary · lab.local", "Daily", "today",
                    "12:40", "Sentinel", "ready", "412 KB",
                    new String[]{"Detections", "Incidents", "Paths to Tier 0", "Model vs rules"}),
            new Report("R-2026-020", "Attack simulation report · S5 and S6", "Simulation", "today",
                    "11:10", "SOC Analyst", "ready", "268 KB",
                    new String[]{"Run list", "Detection coverage", "Hardening follow-up"}),
            new Report("R-2026-019", "Identity risk review", "Weekly", "this week",
                    "Yesterday 17:05", "Sentinel", "ready", "336 KB",
                    new String[]{"Risk distribution", "High-risk identities", "Privilege drift"}),
            new Report("R-2026-018", "Detection quality · model vs Wazuh rules", "Monthly", "November",
                    "2 days ago", "Sentinel", "ready", "512 KB",
                    new String[]{"Metrics", "Confusion matrix", "Feature importance", "Gaps"}),
            new Report("R-2026-017", "Hardening evidence · S10 to S12", "Ad hoc", "this week",
                    "3 days ago", "SOC Analyst", "archived", "190 KB",
                    new String[]{"Service accounts", "Kerberos pre-auth", "Lockout policy"}));

    @Override
    public List<Report> reports() {
        return REPORTS;
    }

    @Override
    public List<String[]> templates() {
        return List.of(
                new String[]{"Executive posture · weekly", "Risk trend, top paths, incidents", "PDF"},
                new String[]{"Incident report", "Attack story, evidence, actions", "PDF"},
                new String[]{"AD hygiene", "Attack surface findings and fixes", "PDF · CSV"},
                new String[]{"Detection coverage", "MITRE matrix and test results", "PDF"});
    }

    @Override
    public List<String[]> scheduled() {
        return List.of(
                new String[]{"Executive posture", "Every Monday 08:00", "ciso@lab.local",
                        "1 Dec", "yes"},
                new String[]{"AD hygiene", "1st of month", "it-ops@lab.local", "1 Dec", "yes"},
                new String[]{"Detection coverage", "Every Friday", "soc@lab.local", "28 Nov", "no"});
    }
}
