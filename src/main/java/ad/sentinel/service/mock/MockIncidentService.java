package ad.sentinel.service.mock;

import ad.sentinel.model.EvidenceItem;
import ad.sentinel.model.Incident;
import ad.sentinel.model.WazuhEvent;
import ad.sentinel.service.IncidentService;

import java.util.List;

/** Two open cases and three contained or closed ones, as in the canonical dataset. */
public class MockIncidentService implements IncidentService {

    private static final List<Incident> INCIDENTS = List.of(
            new Incident("INC-2026-0017", "Identity compromise · john.doe", "high", "investigating",
                    "SOC Analyst", "08:41", "12:38", "john.doe", "WS03", 4, 6,
                    "New source workstation, a group change and a network logon to DC01 within 11 minutes. "
                            + "Compromise not yet confirmed.",
                    new String[]{"T1078", "T1098", "T1021", "T1550"}),
            new Incident("INC-2026-0015", "Kerberoasting on svc-sql", "medium", "investigating",
                    "SOC Analyst", "10:20", "11:05", "svc-sql", "DC01", 1, 3,
                    "RC4-HMAC service ticket for MSSQLSvc requested from 192.168.100.50. "
                            + "Password length increased in hardening step S10.",
                    new String[]{"T1558.003"}),
            new Incident("INC-2026-0016", "Password spray from the Kali host", "high", "contained",
                    "SOC Analyst", "10:02", "10:26", "18 accounts", "DC01", 1, 4,
                    "18 accounts tried with a single password in 9 seconds. Account lockout added in S12.",
                    new String[]{"T1110.003"}),
            new Incident("INC-2026-0014", "AS-REP roasting · h.tazi", "medium", "closed",
                    "SOC Analyst", "10:35", "11:48", "h.tazi", "DC01", 0, 2,
                    "Pre-authentication was disabled on the account. Enabled again in S11; "
                            + "no detection fired because 4768 is not collected yet.",
                    new String[]{"T1558.004"}),
            new Incident("INC-2026-0013", "Logon at 02:13 · m.ouali on WS03", "medium", "closed",
                    "SOC Analyst", "02:13", "09:40", "m.ouali", "WS03", 1, 1,
                    "Logon outside the account baseline, confirmed as planned maintenance by the owner.",
                    new String[]{"T1078"}));

    private static final List<EvidenceItem> EVIDENCE = List.of(
            new EvidenceItem("EV-041", "4624-john.doe-0841.json", "Event export", "4.2 KB",
                    "9f2c8a1d4b7e3c05f61a9d8c2b4e7f10a3d6c9b2e5f8a1d4c7b0e3f6a9d2c5b8",
                    "08:43", "INC-2026-0017", "SOC Analyst", "sealed"),
            new EvidenceItem("EV-042", "4728-group-change.json", "Event export", "3.8 KB",
                    "1a4d7c0b3e6f9a2d5c8b1e4f7a0d3c6b9e2f5a8d1c4b7e0f3a6d9c2b5e8f1a4",
                    "08:46", "INC-2026-0017", "SOC Analyst", "sealed"),
            new EvidenceItem("EV-043", "ws03-sysmon-0841-0852.evtx", "Sysmon log", "1.1 MB",
                    "5c8b1e4f7a0d3c6b9e2f5a8d1c4b7e0f3a6d9c2b5e8f1a4d7c0b3e6f9a2d5c8",
                    "09:02", "INC-2026-0017", "SOC Analyst", "sealed"),
            new EvidenceItem("EV-044", "dc01-4769-svc-sql.json", "Event export", "2.6 KB",
                    "7a0d3c6b9e2f5a8d1c4b7e0f3a6d9c2b5e8f1a4d7c0b3e6f9a2d5c8b1e4f7a0",
                    "10:22", "INC-2026-0015", "SOC Analyst", "sealed"),
            new EvidenceItem("EV-045", "kerberoast-ticket.kirbi", "Captured ticket", "1.9 KB",
                    "3a6d9c2b5e8f1a4d7c0b3e6f9a2d5c8b1e4f7a0d3c6b9e2f5a8d1c4b7e0f3a6",
                    "10:24", "INC-2026-0015", "SOC Analyst", "sealed"),
            new EvidenceItem("EV-046", "spray-4625-batch.csv", "Event export", "18 KB",
                    "2b5e8f1a4d7c0b3e6f9a2d5c8b1e4f7a0d3c6b9e2f5a8d1c4b7e0f3a6d9c2b5",
                    "10:06", "INC-2026-0016", "SOC Analyst", "sealed"),
            new EvidenceItem("EV-047", "graph-snapshot-0900.json", "Graph snapshot", "96 KB",
                    "8f1a4d7c0b3e6f9a2d5c8b1e4f7a0d3c6b9e2f5a8d1c4b7e0f3a6d9c2b5e8f1",
                    "09:00", "INC-2026-0017", "Sentinel", "sealed"),
            new EvidenceItem("EV-048", "model-score-john.doe.json", "Model output", "1.2 KB",
                    "6b9e2f5a8d1c4b7e0f3a6d9c2b5e8f1a4d7c0b3e6f9a2d5c8b1e4f7a0d3c6b9",
                    "09:05", "INC-2026-0017", "Sentinel", "sealed"));

    @Override
    public String age(String incidentId) {
        return switch (incidentId) {
            case "INC-2026-0017" -> "42 min";
            case "INC-2026-0016" -> "1 h";
            case "INC-2026-0015" -> "50 min";
            case "INC-2026-0014" -> "35 min";
            default -> "8 h";
        };
    }

    @Override
    public List<Incident> incidents() {
        return INCIDENTS;
    }

    @Override
    public Incident incident(String id) {
        return INCIDENTS.stream().filter(i -> i.id().equals(id)).findFirst().orElse(INCIDENTS.get(0));
    }

    @Override
    public int openCount() {
        return Lab.OPEN_INCIDENTS;
    }

    @Override
    public List<String[]> story(String incidentId) {
        if ("INC-2026-0015".equals(incidentId)) {
            return List.<String[]>of(
                    new String[]{Lab.T_KERBEROAST.substring(0, 5), "Kerberoasting", "T1558.003",
                            "high", "RC4-HMAC service ticket for MSSQLSvc requested from "
                            + Lab.KALI_IP, "Event 4769 · Wazuh level 12"});
        }
        return List.of(
                new String[]{"08:41", "Unusual authentication", "T1078", "high",
                        "john.doe logs on from WS03, never used in 90 days",
                        "Event 4624 · Wazuh level 8"},
                new String[]{"08:44", "Privilege modification", "T1098", "high",
                        "john.doe added to HELPDESK by it.admin2",
                        "Event 4728 · Wazuh level 10"},
                new String[]{"08:49", "Sensitive resource access", "T1021", "medium",
                        "Network logon from WS03 to DC01",
                        "Event 4624 type 3 · Wazuh level 10"},
                new String[]{"08:52", "Unusual Kerberos pattern", "T1550", "medium",
                        "27 service tickets in 40 s, outside baseline",
                        "Event 4769 · Wazuh level 12"});
    }

    @Override
    public List<String[]> possibleStory(String incidentId) {
        return List.of(
                new String[]{"next", "Credential theft on WS03", "T1003", "theoretical",
                        "SeBackupPrivilege in the new token allows an LSASS dump",
                        "No Sysmon 10 seen · permission only"},
                new String[]{"next", "Reach svc-backup", "T1098", "theoretical",
                        "HELPDESK holds GenericAll on svc-backup",
                        "Permission from the graph of 3 Dec 06:00"},
                new String[]{"next", "Domain Admins", "T1078.002", "theoretical",
                        "svc-backup is a member of Backup Operators",
                        "3 hops in total · path P-01"});
    }

    @Override
    public List<String[]> relatedObjects(String incidentId) {
        return List.of(
                new String[]{"JD", "john.doe", "User · score 82"},
                new String[]{"IA", "it.admin2", "Made the group change"},
                new String[]{"WS", "WS03", "Workstation"},
                new String[]{"DC", "DC01", "Domain controller"});
    }

    @Override
    public List<String> responseActions(String incidentId) {
        return List.of("Reset john.doe password", "Remove from HELPDESK",
                "Isolate WS03 via Wazuh active response");
    }

    @Override
    public List<WazuhEvent> timeline(String incidentId) {
        return List.of(
                new WazuhEvent("08:41:02", 4624, "Successful logon · type 2", "john.doe", "WS03",
                        "192.168.100.23", "medium", 100104, "First logon from WS03 for this account"),
                new WazuhEvent("08:41:40", 1, "Sysmon process create", "john.doe", "WS03",
                        "192.168.100.23", "info", 100110, "explorer.exe → cmd.exe"),
                new WazuhEvent("08:44:02", 4728, "Member added to group", "helpdesk-03", "DC01",
                        "192.168.100.21", "high", 100105, "john.doe added to HELPDESK"),
                new WazuhEvent("08:46:18", 4672, "Special privileges assigned", "john.doe", "WS03",
                        "192.168.100.23", "medium", 100108, "SeBackupPrivilege present in the new token"),
                new WazuhEvent("08:49:18", 4624, "Successful logon · type 3", "john.doe", "DC01",
                        "192.168.100.23", "high", 100104, "Network logon to the domain controller"),
                new WazuhEvent("08:50:05", 3, "Sysmon network connect", "john.doe", "WS03",
                        "192.168.100.23", "info", 100111, "tcp 445 to DC01"),
                new WazuhEvent("08:52:30", 4769, "Kerberos service ticket", "john.doe", "DC01",
                        "192.168.100.23", "high", 100102, "Service ticket pattern never seen before"),
                new WazuhEvent("09:05:00", 0, "Model score", "john.doe", "-", "Sentinel",
                        "high", 0, "Risk 82, confidence 0.81"));
    }

    @Override
    public List<EvidenceItem> evidence() {
        return EVIDENCE;
    }
}
