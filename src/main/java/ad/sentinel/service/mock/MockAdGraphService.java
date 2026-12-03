package ad.sentinel.service.mock;

import ad.sentinel.model.Edge;
import ad.sentinel.model.Host;
import ad.sentinel.model.Identity;
import ad.sentinel.service.AdGraphService;

import java.util.List;

/** AD objects of lab.local, as LDAP on DC01 would return them. */
public class MockAdGraphService implements AdGraphService {

    private static final List<Identity> IDENTITIES = List.of(
            id("john.doe", "John Doe", "User", "OU=Staff", 82, "critical",
                    "New source workstation + group change", "08:41:02", "WS03",
                    new String[]{"Domain Users", "HELPDESK"}, null, "AES256", "2026-01-12", "2026-09-30", 2),
            id("svc-sql", "SQL service account", "Service", "OU=Service accounts", 77, "critical",
                    "Kerberoastable, RC4 encryption", "10:20:40", "WS02",
                    new String[]{"Domain Users", "SQL Operators"}, "MSSQLSvc/dc01.lab.local:1433", "RC4-HMAC",
                    "2025-11-03", "2025-11-03", 1),
            id("m.ouali", "Meryem Ouali", "User", "OU=Staff", 71, "high",
                    "Logon at 02:13, unusual hour and host", "02:13:08", "WS03",
                    new String[]{"Domain Users", "Finance"}, null, "AES256", "2026-02-20", "2026-10-14", 1),
            id("helpdesk-03", "Helpdesk operator 03", "User", "OU=IT", 64, "high",
                    "GenericAll on 6 users", "09:12:44", "WS01",
                    new String[]{"Domain Users", "HELPDESK"}, null, "AES256", "2025-12-08", "2026-08-02", 1),
            id("svc-backup", "Backup service account", "Service", "OU=Service accounts", 61, "high",
                    "Path to Domain Admins, 2 hops", "04:00:11", "DC01",
                    new String[]{"Domain Users", "Backup Operators"}, "backup/dc01.lab.local", "AES256",
                    "2025-10-22", "2025-10-22", 1),
            id("h.tazi", "Hamza Tazi", "User", "OU=Staff", 48, "medium",
                    "Kerberos pre-authentication not required", "10:35:05", "WS01",
                    new String[]{"Domain Users"}, null, "RC4-HMAC", "2026-03-01", "2026-03-01", 0),
            id("svc-web", "Web service account", "Service", "OU=Service accounts", 34, "medium",
                    "Service account, long password set", "07:45:20", "WS02",
                    new String[]{"Domain Users"}, "HTTP/web.lab.local", "AES256", "2025-11-03", "2026-11-28", 1),
            id("svc-deploy", "Deployment service account", "Service", "OU=Service accounts", 29, "medium",
                    "Writes to 3 computer objects", "06:30:00", "WS01",
                    new String[]{"Domain Users"}, "deploy/dc01.lab.local", "AES256", "2025-11-03", "2026-11-28", 0),
            id("Administrator", "Built-in administrator", "Admin", "CN=Users", 44, "medium",
                    "Tier 0 account, logon on DC01 only", "08:02:10", "DC01",
                    new String[]{"Domain Admins", "Administrators"}, null, "AES256", "2025-10-01", "2026-11-01", 1),
            id("a.bennani", "Amine Bennani", "User", "OU=Staff", 22, "low",
                    "Normal pattern", "09:02:01", "WS01",
                    new String[]{"Domain Users", "Finance"}, null, "AES256", "2026-01-20", "2026-10-01", 1),
            id("s.karim", "Sara Karim", "User", "OU=Staff", 18, "low",
                    "Normal pattern", "08:58:33", "WS02",
                    new String[]{"Domain Users", "HR"}, null, "AES256", "2026-01-20", "2026-09-18", 1),
            id("l.haddad", "Leila Haddad", "User", "OU=Staff", 16, "low",
                    "Normal pattern", "09:15:12", "WS01",
                    new String[]{"Domain Users", "HR"}, null, "AES256", "2026-01-20", "2026-09-18", 1),
            id("y.alaoui", "Youssef Alaoui", "User", "OU=IT", 27, "medium",
                    "Admin tooling on WS01", "08:30:40", "WS01",
                    new String[]{"Domain Users", "IT Support"}, null, "AES256", "2025-12-08", "2026-07-11", 1),
            id("n.fassi", "Nada Fassi", "User", "OU=Staff", 12, "low",
                    "Normal pattern", "09:20:05", "WS03",
                    new String[]{"Domain Users", "Finance"}, null, "AES256", "2026-02-02", "2026-10-22", 1),
            id("k.idrissi", "Khalid Idrissi", "User", "OU=Staff", 14, "low",
                    "Normal pattern", "08:44:19", "WS02",
                    new String[]{"Domain Users"}, null, "AES256", "2026-02-02", "2026-10-22", 1),
            id("DC01$", "DC01 computer account", "Computer", "OU=Domain Controllers", 20, "low",
                    "Domain controller", "12:42:00", "DC01",
                    new String[]{"Domain Controllers"}, null, "AES256", "2025-10-01", "2026-11-20", 0),
            id("WS01$", "WS01 computer account", "Computer", "OU=Workstations", 9, "low",
                    "Workstation", "12:41:58", "WS01",
                    new String[]{"Domain Computers"}, null, "AES256", "2025-10-04", "2026-11-20", 0),
            id("WS02$", "WS02 computer account", "Computer", "OU=Workstations", 9, "low",
                    "Workstation", "12:41:59", "WS02",
                    new String[]{"Domain Computers"}, null, "AES256", "2025-10-04", "2026-11-20", 0),
            id("WS03$", "WS03 computer account", "Computer", "OU=Workstations", 11, "low",
                    "Workstation used at 02:13", "12:42:01", "WS03",
                    new String[]{"Domain Computers"}, null, "AES256", "2025-10-04", "2026-11-20", 0));

    private static final List<Host> HOSTS = List.of(
            new Host("DC01", Lab.DC_IP, "Windows Server 2022", "4 GB", "Domain Controller", "001", "active",
                    true, true, 40, "10:42:05", "Administrator", 412, 6,
                    new String[]{"AD DS, DNS, Kerberos KDC", "Wazuh agent 4.7.2 + Sysmon 15.1"}),
            new Host("WS01", "192.168.100.21", "Windows 10", "3 GB", "Workstations", "002", "active",
                    true, true, 18, "10:42:03", "y.alaoui", 96, 14,
                    new String[]{"Target of the password spray", "Wazuh agent 4.7.2 + Sysmon 15.1"}),
            new Host("WS02", "192.168.100.22", "Windows 10", "3 GB", "Workstations", "003", "active",
                    true, true, 34, "10:42:02", "svc-sql", 88, 9,
                    new String[]{"svc-sql ticket requested from here", "Wazuh agent 4.7.2 + Sysmon 15.1"}),
            new Host("WS03", "192.168.100.23", "Windows 11", "3 GB", "Workstations", "004", "active",
                    true, true, 61, "10:42:01", "m.ouali", 74, 3,
                    new String[]{"Logon at 02:13:08 by m.ouali", "New source for john.doe at 08:41"}),
            new Host("KALI", Lab.KALI_IP, "Kali Linux", "2 GB", "not domain-joined", "—", "none",
                    false, false, 100, "10:35:05", "-", 0, 0,
                    new String[]{"Source of S5 and S6 attacks", "No agent: seen only through DC01 events"}));

    private static final List<Edge> EDGES = List.of(
            new Edge("john.doe", "HELPDESK", "MemberOf", "observed", "added 08:44, event 4728"),
            new Edge("HELPDESK", "svc-backup", "GenericAll", "theoretical", "ACL on the service account"),
            new Edge("svc-backup", "Domain Admins", "MemberOf", "theoretical", "Backup Operators to Tier 0"),
            new Edge("john.doe", "WS03", "HasSession", "observed", "4624 type 2 at 08:41"),
            new Edge("WS03", "DC01", "NetworkLogon", "observed", "4624 type 3 at 08:49"),
            new Edge("svc-sql", "WS02", "HasSession", "observed", "service ticket requested 10:20:40"),
            new Edge("WS02", "DC01", "CanRDP", "theoretical", "permission only, never used"),
            new Edge("m.ouali", "WS03", "HasSession", "observed", "4624 at 02:13:08"),
            new Edge("helpdesk-03", "HELPDESK", "MemberOf", "observed", "since 2025-12-08"),
            new Edge("HELPDESK", "john.doe", "GenericAll", "theoretical", "reset password on 6 users"),
            new Edge("svc-deploy", "WS01", "GenericWrite", "theoretical", "computer object"),
            new Edge("Administrator", "Domain Admins", "MemberOf", "observed", "built-in"),
            new Edge("KALI", "DC01", "Kerberos", "observed", "AS-REP request 10:35:05"));

    private static Identity id(String name, String displayName, String kind, String ou, int risk,
                              String band, String reason, String lastLogon, String lastHost,
                              String[] groups, String spn, String encryption, String created,
                              String pwdLastSet, int sessions) {
        boolean kerberoastable = spn != null && "RC4-HMAC".equals(encryption);
        boolean noPreAuth = "h.tazi".equals(name);
        return new Identity(name, displayName, kind, ou, risk, band, reason, lastLogon, lastHost,
                true, kerberoastable, noPreAuth, groups, spn, encryption, created, pwdLastSet, sessions);
    }

    @Override
    public List<Identity> identities() {
        return IDENTITIES;
    }

    @Override
    public Identity identity(String name) {
        return IDENTITIES.stream().filter(i -> i.name().equals(name)).findFirst().orElse(IDENTITIES.get(0));
    }

    @Override
    public List<Host> hosts() {
        return HOSTS;
    }

    @Override
    public Host host(String name) {
        return HOSTS.stream().filter(h -> h.name().equals(name)).findFirst().orElse(HOSTS.get(0));
    }

    @Override
    public List<Edge> edges() {
        return EDGES;
    }

    @Override
    public List<String[]> organisationalUnits() {
        return List.of(
                new String[]{"OU=Staff", "52", "created by create-accounts.ps1"},
                new String[]{"OU=IT", "6", "helpdesk and admin tooling"},
                new String[]{"OU=Service accounts", "4", "svc-sql, svc-web, svc-backup, svc-deploy"},
                new String[]{"OU=Workstations", "3", "WS01, WS02, WS03"},
                new String[]{"OU=Domain Controllers", "1", "DC01"},
                new String[]{"CN=Users", "6", "built-in accounts and groups"});
    }

    @Override
    public List<String[]> groups() {
        return List.of(
                new String[]{"Domain Admins", "2", "Tier 0"},
                new String[]{"Administrators", "3", "Tier 0"},
                new String[]{"Backup Operators", "1", "Tier 0 adjacent"},
                new String[]{"HELPDESK", "4", "Tier 1"},
                new String[]{"IT Support", "3", "Tier 1"},
                new String[]{"SQL Operators", "2", "Tier 2"},
                new String[]{"Finance", "14", "Tier 2"},
                new String[]{"HR", "9", "Tier 2"},
                new String[]{"Domain Users", "60", "all accounts"});
    }

    @Override
    public List<String[]> riskFactors(String identity) {
        return List.of(
                new String[]{"New source workstation WS03", "24"},
                new String[]{"Group change on a privileged path", "21"},
                new String[]{"Path to Domain Admins (3 hops)", "18"},
                new String[]{"Off-hours domain controller access", "12"},
                new String[]{"Password age 23 days", "7"});
    }

    @Override
    public List<String[]> compromiseEvidence(String identity) {
        return List.of(
                new String[]{"for", "Logon from a workstation never used in 90 days"},
                new String[]{"for", "Added to HELPDESK 3 minutes later"},
                new String[]{"for", "TGS burst outside baseline"},
                new String[]{"against", "MFA satisfied at 08:39"},
                new String[]{"against", "Same source IP range as usual"},
                new String[]{"against", "No new process on WS03 in Sysmon"});
    }

    @Override
    public List<String[]> machinesUsing(String identity) {
        return List.of(
                new String[]{"WS03", "new", "4", "08:41"},
                new String[]{"WS01", "usual", "212", "yesterday"},
                new String[]{"WS02", "usual", "38", "12:40"},
                new String[]{"DC01", "sensitive", "1", "08:49"});
    }

    @Override
    public List<String[]> identityFacts(String identity) {
        return List.of(
                new String[]{"Password last changed", "23 days ago"},
                new String[]{"Last authentication", "12:37"},
                new String[]{"Group memberships", "12"},
                new String[]{"Privileged relationships", "7"});
    }

    @Override
    public List<String[]> relationshipQuery() {
        return List.of(
                new String[]{"HELPDESK", "GenericAll", "svc-backup", "14 Nov", "theoretical"},
                new String[]{"john.doe", "MemberOf", "HELPDESK", "3 Dec 08:44", "new"},
                new String[]{"svc-backup", "MemberOf", "Backup Operators", "2 Feb", "theoretical"},
                new String[]{"IT-Admins", "WriteDACL", "GPO Default Domain", "19 Sep", "theoretical"},
                new String[]{"john.doe", "HasSession", "WS03", "3 Dec 08:41", "observed"},
                new String[]{"WS03", "AdminTo", "DC01", "3 Dec 08:49", "observed"});
    }

    @Override
    public List<String[]> edgeTypeCounts() {
        return List.of(
                new String[]{"MemberOf", "180"},
                new String[]{"HasSession", "64"},
                new String[]{"AdminTo", "22"},
                new String[]{"GenericAll", "9"},
                new String[]{"WriteDACL", "4"},
                new String[]{"Owns", "6"},
                new String[]{"CanRDP", "31"});
    }

    @Override
    public int totalObjects() {
        return Lab.AD_OBJECTS;
    }

    @Override
    public int identityCount() {
        return Lab.IDENTITIES;
    }

    @Override
    public int highRiskCount() {
        return Lab.HIGH_RISK;
    }

    @Override
    public int[] riskDistribution() {
        return Lab.RISK_DISTRIBUTION.clone();
    }
}
