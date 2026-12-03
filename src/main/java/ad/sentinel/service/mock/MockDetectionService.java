package ad.sentinel.service.mock;

import ad.sentinel.model.Baseline;
import ad.sentinel.model.Detection;
import ad.sentinel.model.Rule;
import ad.sentinel.model.Technique;
import ad.sentinel.service.DetectionService;

import java.util.List;

/**
 * The trained model (Random Forest on per-account, per-hour features) next to the
 * custom Wazuh rules (IDs 100100+), with the differences the lab is meant to show:
 * the rules miss AS-REP roasting (4768 is not collected yet) and the unusual
 * hour / machine, and the model misses AS-REP too.
 */
public class MockDetectionService implements DetectionService {

    private static final List<Detection> DETECTIONS = List.of(
            new Detection("D-108", Lab.T_UNUSUAL_HOUR, "Logon at an unusual hour", "m.ouali", "WS03",
                    "T1078", "high", "model", 0.93, 0, "open",
                    "02:13 is outside the account baseline; WS03 is a new host for this account"),
            new Detection("D-107", Lab.T_ASREP, "AS-REP roasting", "h.tazi", "DC01",
                    "T1558.004", "critical", "none", 0.00, 0, "missed",
                    "Pre-authentication disabled; 4768 is not collected yet, so neither engine fires"),
            new Detection("D-106", Lab.T_KERBEROAST, "Kerberoasting", "svc-sql", "DC01",
                    "T1558.003", "critical", "both", 0.96, 100102, "open",
                    "RC4-HMAC service ticket for MSSQLSvc requested from the Kali host"),
            new Detection("D-105", Lab.T_SPRAY, "Password spray", "18 accounts", "DC01",
                    "T1110.003", "high", "both", 0.89, 100100, "contained",
                    "18 accounts, one password, 9 seconds, all from 192.168.100.50"),
            new Detection("D-104", "08:52:30", "Unusual Kerberos pattern", "john.doe", "DC01",
                    "T1550", "high", "model", 0.81, 0, "open",
                    "Service ticket pattern never seen for this account"),
            new Detection("D-103", "08:49:18", "Network logon to the domain controller", "john.doe", "DC01",
                    "T1021", "high", "both", 0.86, 100104, "open",
                    "First network logon to DC01 from this account"),
            new Detection("D-102", "08:44:02", "Privileged group change", "john.doe", "DC01",
                    "T1098", "high", "rules", 0.00, 100105, "open",
                    "Added to HELPDESK by helpdesk-03"),
            new Detection("D-101", "08:41:02", "New source workstation", "john.doe", "WS03",
                    "T1078", "medium", "model", 0.78, 0, "open",
                    "WS03 has never been used by this account"));

    private static final List<Rule> RULES = List.of(
            new Rule("100100", "12", "Password spray from a single source",
                    "More than 10 failed logons (4625) for different accounts in 60 s from one IP",
                    "T1110.003", 1, true, "4625 · distinct accounts > 10 · same srcip"),
            new Rule("100101", "5", "Single failed logon",
                    "One 4625 for an account, used as a feature rather than an alert", "T1110", 23, true,
                    "4625 · count = 1"),
            new Rule("100102", "12", "Kerberoasting: RC4 service ticket",
                    "4769 with encryption type 0x17 for an account that has an SPN", "T1558.003", 1, true,
                    "4769 · enc = 0x17 · spn present"),
            new Rule("100103", "13", "AS-REP roasting: TGT without pre-authentication",
                    "4768 with pre-auth type 0 — waiting for 4768 to be collected", "T1558.004", 0, false,
                    "4768 · preauth = 0"),
            new Rule("100104", "3", "Successful logon",
                    "4624 enriched with logon type and source host", "T1078", 412, true, "4624"),
            new Rule("100105", "10", "Member added to a privileged group",
                    "4728 or 4732 for HELPDESK, Backup Operators or Domain Admins", "T1098", 1, true,
                    "4728 · group in watchlist"),
            new Rule("100106", "8", "Logon outside working hours",
                    "4624 between 22:00 and 06:00 — static window, not a per-account baseline", "T1078", 0, false,
                    "4624 · hour in 22..06"),
            new Rule("100107", "3", "Logoff", "4634 session close, used for session length features", "-", 388,
                    true, "4634"),
            new Rule("100110", "4", "Sysmon process create",
                    "Sysmon event 1, command line kept for the timeline", "T1059", 1204, true, "sysmon · id = 1"),
            new Rule("100111", "4", "Sysmon network connect",
                    "Sysmon event 3, used for lateral movement features", "T1021", 862, true, "sysmon · id = 3"));

    private static final List<Technique> TECHNIQUES = List.of(
            new Technique("T1110.003", "Password spraying", "Credential Access", "detected", 1, "model + rules",
                    "Spray from Kali at " + Lab.T_SPRAY),
            new Technique("T1558.003", "Kerberoasting", "Credential Access", "detected", 1, "model + rules",
                    "svc-sql RC4 ticket at " + Lab.T_KERBEROAST),
            new Technique("T1558.004", "AS-REP roasting", "Credential Access", "missed", 1, "none",
                    "Needs event 4768, not collected yet"),
            new Technique("T1078", "Valid accounts", "Defense Evasion", "detected", 2, "model",
                    "New source workstation and the 02:13 logon"),
            new Technique("T1098", "Account manipulation", "Persistence", "detected", 1, "rules",
                    "john.doe added to HELPDESK"),
            new Technique("T1021", "Remote services", "Lateral Movement", "detected", 1, "model + rules",
                    "Network logon to DC01"),
            new Technique("T1550", "Use of alternate authentication material", "Lateral Movement", "detected", 1,
                    "model", "Unusual Kerberos pattern for john.doe"),
            new Technique("T1003", "OS credential dumping", "Credential Access", "not seen", 0, "rules",
                    "No LSASS access recorded in the lab"),
            new Technique("T1207", "Rogue domain controller", "Defense Evasion", "not seen", 0, "none",
                    "Out of scope for the lab"));

    private static final double[] JOHN_HOURLY = {
            0.02, 0.01, 0.01, 0, 0, 0, 0.04, 0.22, 0.86, 0.92, 0.88, 0.74,
            0.52, 0.68, 0.81, 0.77, 0.64, 0.31, 0.12, 0.06, 0.03, 0.02, 0.02, 0.01};
    private static final double[] JOHN_TODAY = {
            0.02, 0.01, 0.01, 0, 0, 0, 0.04, 0.26, 0.94, 0.91, 0.88, 0.74,
            0.52, 0.68, 0.81, 0.77, 0.64, 0.31, 0.12, 0.06, 0.03, 0.02, 0.02, 0.01};
    private static final double[] OUALI_HOURLY = {
            0.01, 0.01, 0.00, 0, 0, 0, 0.02, 0.18, 0.72, 0.84, 0.79, 0.66,
            0.48, 0.62, 0.74, 0.70, 0.55, 0.26, 0.09, 0.04, 0.02, 0.01, 0.01, 0.01};
    private static final double[] OUALI_TODAY = {
            0.01, 0.01, 0.96, 0, 0, 0, 0.02, 0.18, 0.72, 0.84, 0.79, 0.66,
            0.48, 0.62, 0.74, 0.70, 0.55, 0.26, 0.09, 0.04, 0.02, 0.01, 0.01, 0.01};

    private static final List<Baseline> BASELINES = List.of(
            new Baseline("john.doe", JOHN_HOURLY, JOHN_TODAY, "08:00 – 17:00", "WS01, WS02", 2.4,
                    "new source host WS03"),
            new Baseline("m.ouali", OUALI_HOURLY, OUALI_TODAY, "08:00 – 17:00", "WS01", 4.8,
                    "logon at 02:13 on WS03"),
            new Baseline("svc-sql", new double[]{
                    0.44, 0.42, 0.40, 0.41, 0.43, 0.45, 0.52, 0.61, 0.72, 0.78, 0.74, 0.70,
                    0.66, 0.68, 0.71, 0.69, 0.62, 0.55, 0.50, 0.47, 0.45, 0.44, 0.43, 0.42},
                    new double[]{
                            0.44, 0.42, 0.40, 0.41, 0.43, 0.45, 0.52, 0.61, 0.72, 0.95, 0.74, 0.70,
                            0.66, 0.68, 0.71, 0.69, 0.62, 0.55, 0.50, 0.47, 0.45, 0.44, 0.43, 0.42},
                    "continuous", "WS02, DC01", 3.1, "ticket encryption fell back to RC4"),
            new Baseline("h.tazi", new double[]{
                    0.03, 0.02, 0.01, 0, 0, 0, 0.05, 0.3, 0.7, 0.75, 0.7, 0.6,
                    0.45, 0.6, 0.7, 0.65, 0.5, 0.2, 0.08, 0.04, 0.03, 0.02, 0.02, 0.02},
                    new double[]{
                            0.03, 0.02, 0.01, 0, 0, 0, 0.05, 0.3, 0.7, 0.75, 0.7, 0.6,
                            0.45, 0.6, 0.7, 0.65, 0.5, 0.2, 0.08, 0.04, 0.03, 0.02, 0.02, 0.02},
                    "08:00 – 17:00", "WS01", 0.6, "nothing unusual in the logon features"));

    @Override
    public List<Detection> detections() {
        return DETECTIONS;
    }

    @Override
    public List<Rule> rules() {
        return RULES;
    }

    @Override
    public List<Baseline> baselines() {
        return BASELINES;
    }

    @Override
    public Baseline baseline(String account) {
        return BASELINES.stream().filter(b -> b.account().equals(account)).findFirst().orElse(BASELINES.get(0));
    }

    @Override
    public List<Technique> techniques() {
        return TECHNIQUES;
    }

    @Override
    public double[] modelMetrics() {
        return new double[]{0.94, 0.88, Lab.MODEL_F1};
    }

    @Override
    public double[] ruleMetrics() {
        return new double[]{0.85, 0.72, Lab.RULES_F1};
    }

    @Override
    public int[] modelConfusion() {
        return new int[]{7, 1, 1, 63};
    }

    @Override
    public List<Object[]> featureImportance() {
        return List.of(
                new Object[]{"failed logons per hour", 0.26},
                new Object[]{"logon hour vs baseline", 0.21},
                new Object[]{"new source host", 0.18},
                new Object[]{"distinct accounts per source IP", 0.14},
                new Object[]{"service ticket encryption", 0.11},
                new Object[]{"group membership changes", 0.06},
                new Object[]{"session length", 0.04});
    }

    @Override
    public List<String[]> engineComparison() {
        return List.of(
                new String[]{"Password spraying", Lab.T_SPRAY, "yes", "yes", "both engines agree"},
                new String[]{"Kerberoasting", Lab.T_KERBEROAST, "yes", "yes", "RC4 ticket plus SPN"},
                new String[]{"AS-REP roasting", Lab.T_ASREP, "no", "no", "4768 not collected yet"},
                new String[]{"Unusual hour", Lab.T_UNUSUAL_HOUR, "no", "yes", "rules use a static window"},
                new String[]{"Unusual machine", "11:05:00", "no", "yes", "no rule for unseen host pairs"},
                new String[]{"Group change", "08:44:00", "yes", "no", "4728 on a watched group"});
    }

    /** Office-hours shape used for every weekday of the baseline heat map. */
    private static final double[] WORKDAY = {
            0, 0, 0, 0, 0, 0, 0, 0.15, 0.55, 0.8, 0.7, 0.62,
            0.4, 0.66, 0.78, 0.6, 0.45, 0.2, 0.08, 0, 0, 0, 0, 0};

    @Override
    public double[][] weeklyLogons(String account) {
        double[][] week = new double[7][24];
        for (int day = 0; day < 7; day++) {
            double scale = day >= 5 ? 0.06 : 1 - (day % 3) * 0.12;
            for (int hour = 0; hour < 24; hour++) {
                week[day][hour] = WORKDAY[hour] * scale;
            }
        }
        if ("m.ouali".equals(account)) {
            week[3][2] = 0.9;
            week[3][3] = 0.7;
        } else if ("john.doe".equals(account)) {
            week[4][8] = 0.95;
        } else if ("svc-sql".equals(account)) {
            for (int day = 0; day < 7; day++) {
                for (int hour = 0; hour < 24; hour++) {
                    week[day][hour] = 0.45;
                }
            }
            week[3][10] = 0.95;
        }
        return week;
    }

    @Override
    public boolean[][] weeklyAnomalies(String account) {
        boolean[][] flags = new boolean[7][24];
        if ("m.ouali".equals(account)) {
            flags[3][2] = true;
            flags[3][3] = true;
        } else if ("john.doe".equals(account)) {
            flags[4][8] = true;
        } else if ("svc-sql".equals(account)) {
            flags[3][10] = true;
        }
        return flags;
    }

    @Override
    public List<String[]> deviationFactors(String account) {
        if ("svc-sql".equals(account)) {
            return List.of(
                    new String[]{"Logon hours", "22"},
                    new String[]{"New machines", "15"},
                    new String[]{"Auth frequency", "48"},
                    new String[]{"Kerberos activity", "88"},
                    new String[]{"LDAP queries", "35"},
                    new String[]{"Privilege use", "44"});
        }
        if ("john.doe".equals(account)) {
            return List.of(
                    new String[]{"Logon hours", "34"},
                    new String[]{"New machines", "86"},
                    new String[]{"Auth frequency", "52"},
                    new String[]{"Kerberos activity", "40"},
                    new String[]{"LDAP queries", "25"},
                    new String[]{"Privilege use", "77"});
        }
        return List.of(
                new String[]{"Logon hours", "82"},
                new String[]{"New machines", "74"},
                new String[]{"Auth frequency", "61"},
                new String[]{"Kerberos activity", "55"},
                new String[]{"LDAP queries", "18"},
                new String[]{"Privilege use", "40"});
    }

    @Override
    public List<String[]> peerComparison(String account) {
        return List.of(
                new String[]{"Distinct hosts \u00b7 7 d", "3", "4"},
                new String[]{"Peer median", "1", "4"},
                new String[]{"DC logons \u00b7 7 d", "2", "4"},
                new String[]{"Peer median ", "0.1", "4"});
    }

    @Override
    public List<String[]> combinedSignals(String account) {
        return List.of(
                new String[]{"Unusual hour", "02:14 Thu"},
                new String[]{"New machine", "WS02 \u2192 DC01"},
                new String[]{"Sensitive server", "DC01"},
                new String[]{"Group change", ""});
    }

    @Override
    public String peerGroup(String account) {
        return "svc-sql".equals(account) ? "Service accounts (4 accounts)" : "Finance (12 users)";
    }

    @Override
    public List<String[]> attackMatrix() {
        return List.of(
                new String[]{"Initial Access", "T1078", "Valid Accounts", "covered"},
                new String[]{"Persistence", "T1098", "Account Manipulation", "covered"},
                new String[]{"Persistence", "T1136", "Create Account", "covered"},
                new String[]{"Privilege Escalation", "T1484.001", "Group Policy Modification", "partial"},
                new String[]{"Privilege Escalation", "T1078.002", "Domain Accounts", "covered"},
                new String[]{"Defense Evasion", "T1207", "Rogue Domain Controller", "missing"},
                new String[]{"Defense Evasion", "T1550", "Alternate Auth Material", "partial"},
                new String[]{"Credential Access", "T1110.003", "Password Spraying", "covered"},
                new String[]{"Credential Access", "T1558.003", "Kerberoasting", "covered"},
                new String[]{"Credential Access", "T1558.004", "AS-REP Roasting", "covered"},
                new String[]{"Credential Access", "T1003.006", "DCSync", "covered"},
                new String[]{"Credential Access", "T1558.001", "Golden Ticket", "partial"},
                new String[]{"Discovery", "T1087.002", "Domain Account", "partial"},
                new String[]{"Discovery", "T1069.002", "Domain Groups", "partial"},
                new String[]{"Discovery", "T1482", "Domain Trust", "missing"},
                new String[]{"Lateral Movement", "T1021", "Remote Services", "covered"},
                new String[]{"Lateral Movement", "T1550.002", "Pass the Hash", "partial"},
                new String[]{"Lateral Movement", "T1550.003", "Pass the Ticket", "partial"},
                new String[]{"Lateral Movement", "T1570", "Lateral Tool Transfer", "covered"});
    }

    @Override
    public List<String[]> coverageRows() {
        return List.of(
                new String[]{"Password Guessing", "T1110.001", "Password spray from one source",
                        "4625, 4771", "Active", "1 Dec"},
                new String[]{"Kerberoasting", "T1558.003", "RC4 service ticket",
                        "4769", "Tested", "2 Dec"},
                new String[]{"DCSync", "T1003.006", "Replication by non-DC",
                        "4662", "Active", "28 Nov"},
                new String[]{"Golden Ticket", "T1558.001", "TGT lifetime anomaly",
                        "4769, 4624", "Partial", "never"},
                new String[]{"DCShadow", "T1207", "\u2014",
                        "DC replication metadata", "Missing", "\u2014"},
                new String[]{"AS-REP Roasting", "T1558.004", "TGT without pre-auth",
                        "4768 (to add)", "Partial", "3 Dec"});
    }

    @Override
    public List<String[]> logSources() {
        return List.of(
                new String[]{"Windows Security \u00b7 DC01", "100"},
                new String[]{"Windows Security \u00b7 WS01\u2013WS03", "100"},
                new String[]{"Sysmon \u00b7 all 4 machines", "100"},
                new String[]{"Kerberos TGT 4768", "0.5"},
                new String[]{"LDAP query auditing", "0.5"});
    }

    @Override
    public List<String> coverageGaps() {
        return List.of(
                "T1207 Rogue DC (DCShadow): needs DC replication monitoring.",
                "T1482 Domain Trust Discovery: needs LDAP query auditing on DCs.");
    }

    @Override
    public List<String[]> credentialThreats() {
        return List.of(
                new String[]{"Password spraying", "T1110.003", "1",
                        "4625 bursts from one source · last at 10:02"},
                new String[]{"Kerberoasting", "T1558.003", "1",
                        "4769 with RC4 (0x17) · last at 10:20"},
                new String[]{"AS-REP roasting", "T1558.004", "1",
                        "4768 with pre-auth type 0 · last at 10:35"},
                new String[]{"Unusual hour / machine", "T1078", "2",
                        "4624 off baseline · last at 02:13"});
    }

    @Override
    public List<String[]> exposedAccounts() {
        return List.of(
                new String[]{"svc-sql", "MSSQLSvc/ws02.lab.local", "RC4 allowed", "12 chars",
                        "Kerberoastable", "77", "no"},
                new String[]{"svc-web", "HTTP/ws01.lab.local", "AES only", "28 chars",
                        "hardened", "18", "yes"},
                new String[]{"h.tazi", "—", "pre-auth not required", "—",
                        "AS-REP roastable", "66", "no"});
    }

    @Override
    public double[] failedLogonSeries() {
        return new double[]{
                2, 1, 3, 2, 1, 2, 4, 3, 2, 1, 2, 3,
                58, 9, 3, 2, 1, 2, 1, 2, 3, 2, 1, 2};
    }

    @Override
    public List<String[]> modelFacts() {
        return List.of(
                new String[]{"Algorithm", "Random Forest"},
                new String[]{"Split", "70 % train · 30 % test"},
                new String[]{"Labels", "attack times noted in S5–S6"},
                new String[]{"Top feature", "failed_logons (4625)"});
    }

    @Override
    public List<String> featureNames() {
        return List.of("failed_logons (4625)", "distinct_target_accounts", "tgs_requests (4769)",
                "rc4_tgs_ratio", "asrep_requests (4768)", "logon_hour_deviation",
                "new_host_flag", "distinct_hosts");
    }
}
