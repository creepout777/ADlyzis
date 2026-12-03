package ad.sentinel.service.mock;

import ad.sentinel.model.ChatTurn;
import ad.sentinel.model.Decoy;
import ad.sentinel.model.IntelMatch;
import ad.sentinel.service.IntelService;

import java.util.List;

/** Offline intelligence snapshot, deception decoys and the assistant transcript. */
public class MockIntelService implements IntelService {

    private static final List<IntelMatch> MATCHES = List.of(
            new IntelMatch("192.168.100.50", "IPv4", "Lab attacker list", "confirmed", "10:02:14",
                    "4625 burst, 4769 RC4 request", "The Kali host, added by hand for the lab"),
            new IntelMatch("GetUserSPNs.py", "Tool", "Impacket signatures", "high", "10:20:40",
                    "Sysmon 1 command line on KALI", "Not monitored: inferred from the DC01 events"),
            new IntelMatch("kerbrute_windows_amd64.exe", "Tool", "Impacket signatures", "medium", "10:02:14",
                    "Spray pattern on DC01", "Binary never seen on a monitored host"),
            new IntelMatch("RC4-HMAC service tickets", "Pattern", "MITRE T1558.003", "high", "10:20:40",
                    "4769 encryption 0x17", "Downgrade to RC4 is the roasting signature"),
            new IntelMatch("Pre-auth disabled accounts", "Pattern", "MITRE T1558.004", "high", "10:35:05",
                    "h.tazi userAccountControl", "Needs event 4768 to be collected"));

    private static final List<Decoy> DECOYS = List.of(
            new Decoy("adm.legacy.backup", "Fake admin account", "no rights", "alerting", 1,
                    "2 Dec 03:11", "Touched by a failed logon from KALI"),
            new Decoy("svc-backup-old", "Service account with SPN (honey SPN)", "no rights",
                    "armed", 0, "—", "SPN set, password never used by any service"),
            new Decoy("HR-Payroll-Share", "Decoy file share", "lab only", "armed", 0, "—",
                    "Access is audited, no real data"),
            new Decoy("tier0-break-glass", "Decoy in a sensitive-looking group", "no rights",
                    "armed", 0, "—", "Empty group with a tempting name"));

    private static final List<ChatTurn> TRANSCRIPT = List.of(
            new ChatTurn("user", "What happened with john.doe this morning?", new String[]{}),
            new ChatTurn("assistant",
                    "Between 08:41 and 08:52 john.doe logged on from WS03 for the first time, was added to "
                            + "HELPDESK by helpdesk-03, then opened a network logon to DC01 and requested an "
                            + "unusual Kerberos service ticket. The model scored the account 82. "
                            + "Compromise is not yet confirmed.",
                    new String[]{"4624 08:41:02", "4728 08:44:02", "4624 08:49:18", "4769 08:52:30"}),
            new ChatTurn("user", "Does that open a path to Domain Admins?", new String[]{}),
            new ChatTurn("assistant",
                    "Yes. P-01 runs john.doe → HELPDESK → svc-backup → Domain Admins in three hops. "
                            + "The HELPDESK GenericAll on svc-backup is the only theoretical step; removing it "
                            + "closes the top critical path.",
                    new String[]{"P-01", "Edge GenericAll HELPDESK→svc-backup"}),
            new ChatTurn("user", "Why did the Wazuh rules stay quiet at 02:13?", new String[]{}),
            new ChatTurn("assistant",
                    "Rule 100106 uses a fixed 22:00–06:00 window and is disabled in this lab, so the 02:13:08 "
                            + "logon by m.ouali on WS03 only shows up in the model, which compares the hour with "
                            + "that account's own baseline.",
                    new String[]{"Rule 100106", "Detection D-108"}));

    @Override
    public List<IntelMatch> matches() {
        return MATCHES;
    }

    @Override
    public List<Decoy> decoys() {
        return DECOYS;
    }

    @Override
    public List<ChatTurn> transcript() {
        return TRANSCRIPT;
    }

    @Override
    public List<String> suggestedQuestions() {
        return List.of(
                "Show me all paths to Domain Admins",
                "What changed in the domain in the last 24 hours?",
                "Which privileged accounts behave unusually?",
                "Explain the Kerberoasting detection on svc-sql",
                "What is the impact of disabling john.doe?");
    }

    @Override
    public List<String[]> lastDecoyTouch() {
        return List.of(
                new String[]{"Event", "4625 failed logon"},
                new String[]{"Source host", "KALI"},
                new String[]{"Source account", "contractor.7"},
                new String[]{"Wazuh level", "14"});
    }

    @Override
    public List<String[]> indicators() {
        return List.of(
                new String[]{"192.168.100.50", "IP", "Lab attacker (Kali)", "312 matches",
                        "4625, 4769, 4768"},
                new String[]{"Rubeus.exe", "File name", "Kerberoasting tool", "0 matches",
                        "Sysmon 1"},
                new String[]{"GetUserSPNs", "Tool", "Impacket Kerberoasting", "via 4769",
                        "from Kali"},
                new String[]{"GetNPUsers", "Tool", "Impacket AS-REP roasting", "via 4768",
                        "from Kali"});
    }

    @Override
    public List<String[]> labTechniques() {
        return List.of(
                new String[]{"Password spraying", "T1110.003"},
                new String[]{"Kerberoasting", "T1558.003"},
                new String[]{"AS-REP roasting", "T1558.004"},
                new String[]{"Valid accounts (odd hour/host)", "T1078"});
    }

    @Override
    public List<String[]> guardrails() {
        return List.of(
                new String[]{"Data scope", "LAB.LOCAL only"},
                new String[]{"Write actions", "approval required"},
                new String[]{"Every answer", "cites its events"},
                new String[]{"Audit", "all prompts logged"});
    }

    @Override
    public String[] suggestedAction() {
        return new String[]{"Suggested action needs your approval",
                "Remove john.doe from HELPDESK. This closes path P-01 and 2 others. "
                        + "It may block helpdesk work for this user."};
    }
}
