package ad.sentinel.service.mock;

import ad.sentinel.model.AttackPath;
import ad.sentinel.model.DriftEvent;
import ad.sentinel.service.AttackPathService;

import java.util.List;

/** Five paths to Tier 0, three of them critical, plus blast radius and drift. */
public class MockAttackPathService implements AttackPathService {

    private static final List<AttackPath> PATHS = List.of(
            new AttackPath("P-01", "john.doe → HELPDESK → svc-backup → Domain Admins",
                    "observed", 3, 94,
                    List.of("john.doe", "HELPDESK", "svc-backup", "Domain Admins"),
                    List.of("MemberOf", "GenericAll", "MemberOf"),
                    "Remove HELPDESK GenericAll on svc-backup",
                    "The group change at 08:44 opened this path"),
            new AttackPath("P-02", "svc-sql → WS02 → DC01", "theoretical", 2, 81,
                    List.of("svc-sql", "WS02", "DC01"),
                    List.of("HasSession", "CanRDP"),
                    "Set a 25-character password and AES-only encryption",
                    "Permission only: the RDP right has never been used"),
            new AttackPath("P-03", "m.ouali → WS03 → DC01", "observed", 2, 72,
                    List.of("m.ouali", "WS03", "DC01"),
                    List.of("HasSession", "NetworkLogon"),
                    "Restrict interactive logon on WS03 to its owner",
                    "Logon at 02:13:08 came through this path"),
            new AttackPath("P-04", "helpdesk-03 → HELPDESK → john.doe", "theoretical", 2, 58,
                    List.of("helpdesk-03", "HELPDESK", "john.doe"),
                    List.of("MemberOf", "GenericAll"),
                    "Scope helpdesk password resets to a dedicated OU",
                    "GenericAll on 6 staff accounts"),
            new AttackPath("P-05", "svc-deploy → WS01 → DC01", "theoretical", 2, 41,
                    List.of("svc-deploy", "WS01", "DC01"),
                    List.of("GenericWrite", "NetworkLogon"),
                    "Remove GenericWrite on the WS01 computer object",
                    "Deployment account can rewrite a computer object"));

    private static final List<DriftEvent> DRIFT = List.of(
            new DriftEvent("08:44", "john.doe", "added", "HELPDESK", "helpdesk-03", "high", false),
            new DriftEvent("Yesterday 16:20", "svc-deploy", "granted GenericWrite", "WS01$", "Administrator",
                    "medium", false),
            new DriftEvent("Yesterday 11:05", "y.alaoui", "added", "IT Support", "Administrator", "low", false),
            new DriftEvent("2 days ago 09:40", "test.user", "added", "Domain Admins", "Administrator", "critical",
                    true),
            new DriftEvent("3 days ago 14:12", "svc-backup", "added", "Backup Operators", "Administrator",
                    "high", false),
            new DriftEvent("4 days ago 10:00", "helpdesk-03", "granted GenericAll", "OU=Staff", "Administrator",
                    "high", false));

    @Override
    public List<AttackPath> paths() {
        return PATHS;
    }

    @Override
    public AttackPath path(String id) {
        return PATHS.stream().filter(p -> p.id().equals(id)).findFirst().orElse(PATHS.get(0));
    }

    @Override
    public List<String[]> blastRadius(String identity) {
        return List.of(
                new String[]{"User", "helpdesk-03", "same group, can reset passwords"},
                new String[]{"User", "a.bennani", "password reset through HELPDESK"},
                new String[]{"User", "s.karim", "password reset through HELPDESK"},
                new String[]{"User", "l.haddad", "password reset through HELPDESK"},
                new String[]{"User", "n.fassi", "password reset through HELPDESK"},
                new String[]{"User", "svc-backup", "GenericAll from HELPDESK"},
                new String[]{"Computer", "WS03", "active session"},
                new String[]{"Computer", "WS01", "logon right through HELPDESK"},
                new String[]{"Computer", "DC01", "network logon observed at 08:49"},
                new String[]{"Group", "HELPDESK", "member since 08:44"},
                new String[]{"Group", "Domain Admins", "reachable in 2 more hops"},
                new String[]{"Critical asset", "DC01 · AD database", "ntds.dit through Backup Operators"},
                new String[]{"Critical asset", "File share \\\\DC01\\Finance", "readable through HELPDESK"});
    }

    @Override
    public int[] blastRadiusBreakdown(String identity) {
        return new int[]{6, 3, 2, 2};
    }

    @Override
    public List<String[]> snapshots() {
        return List.of(
                new String[]{"4 days ago", "94", "128", "4"},
                new String[]{"3 days ago", "95", "131", "5"},
                new String[]{"2 days ago", "96", "134", "6"},
                new String[]{"Yesterday", "96", "133", "5"},
                new String[]{"Today 08:00", "96", "133", "4"},
                new String[]{"Today 08:44", "96", "134", "5"},
                new String[]{"Now", "96", "134", "5"});
    }

    @Override
    public List<DriftEvent> drift() {
        return DRIFT;
    }

    @Override
    public List<String[]> surfaceFindings() {
        return List.of(
                new String[]{"Service accounts", "svc-sql password 12 characters, RC4 allowed",
                        "fixed", "S10"},
                new String[]{"Service accounts", "svc-web and svc-deploy now 25 characters, AES only",
                        "fixed", "S10"},
                new String[]{"Kerberos", "h.tazi had pre-authentication disabled", "fixed", "S11"},
                new String[]{"Authentication", "No account lockout policy", "fixed", "S12"},
                new String[]{"Delegation", "HELPDESK holds GenericAll on 6 staff accounts", "open", "-"},
                new String[]{"Delegation", "svc-deploy holds GenericWrite on WS01$", "open", "-"},
                new String[]{"Logging", "Event 4768 is not collected, AS-REP cannot be detected", "open", "S4"},
                new String[]{"Tier 0", "Backup Operators reachable from HELPDESK", "open", "-"});
    }
}
