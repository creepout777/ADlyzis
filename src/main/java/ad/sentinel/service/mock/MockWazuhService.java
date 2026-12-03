package ad.sentinel.service.mock;

import ad.sentinel.model.DataSourceInfo;
import ad.sentinel.model.Sensor;
import ad.sentinel.model.WazuhEvent;
import ad.sentinel.service.WazuhService;

import java.util.List;

/** Wazuh manager, indexer and the four agents of the lab. */
public class MockWazuhService implements WazuhService {

    private static final List<Sensor> SENSORS = List.of(
            new Sensor("001", "DC01", Lab.DC_IP, "4.7.2", "active", "10:42:05", true, 42,
                    new String[]{"Security", "System", "Sysmon"}),
            new Sensor("002", "WS01", "192.168.100.21", "4.7.2", "active", "10:42:03", true, 18,
                    new String[]{"Security", "Sysmon"}),
            new Sensor("003", "WS02", "192.168.100.22", "4.7.2", "active", "10:42:02", true, 16,
                    new String[]{"Security", "Sysmon"}),
            new Sensor("004", "WS03", "192.168.100.23", "4.7.2", "active", "10:42:01", true, 21,
                    new String[]{"Security", "Sysmon"}));

    private static final List<WazuhEvent> EVENTS = List.of(
            new WazuhEvent("10:42:07", 4624, "Successful logon", "a.bennani", "WS01", "192.168.100.21",
                    "info", 100104, "Logon type 2, interactive"),
            new WazuhEvent(Lab.T_ASREP, 4768, "Kerberos TGT requested", "h.tazi", "DC01", Lab.KALI_IP,
                    "critical", 100103, "No pre-authentication, RC4 reply: AS-REP roasting"),
            new WazuhEvent("10:33:12", 4624, "Successful logon", "svc-web", "WS02", "192.168.100.22",
                    "info", 100104, "Logon type 3, network"),
            new WazuhEvent(Lab.T_KERBEROAST, 4769, "Kerberos service ticket", "svc-sql", "DC01", Lab.KALI_IP,
                    "critical", 100102, "Ticket encryption RC4-HMAC for MSSQLSvc: Kerberoasting"),
            new WazuhEvent("10:14:55", 4625, "Failed logon", "k.idrissi", "WS01", "192.168.100.21",
                    "low", 100101, "Bad password, single attempt"),
            new WazuhEvent(Lab.T_SPRAY, 4625, "Failed logon burst", "18 accounts", "DC01", Lab.KALI_IP,
                    "high", 100100, "18 accounts, one password, 9 seconds: password spray"),
            new WazuhEvent("09:12:44", 4624, "Successful logon", "helpdesk-03", "WS01", "192.168.100.21",
                    "info", 100104, "Logon type 2, interactive"),
            new WazuhEvent("08:52:30", 4769, "Kerberos service ticket", "john.doe", "DC01", "192.168.100.23",
                    "high", 100102, "Unusual service ticket pattern"),
            new WazuhEvent("08:49:18", 4624, "Successful logon", "john.doe", "DC01", "192.168.100.23",
                    "high", 100104, "Logon type 3, network logon to the domain controller"),
            new WazuhEvent("08:44:02", 4728, "Member added to group", "john.doe", "DC01", "192.168.100.23",
                    "high", 100105, "Added to HELPDESK by helpdesk-03"),
            new WazuhEvent("08:41:02", 4624, "Successful logon", "john.doe", "WS03", "192.168.100.23",
                    "medium", 100104, "First logon from WS03, new source workstation"),
            new WazuhEvent(Lab.T_UNUSUAL_HOUR, 4624, "Successful logon", "m.ouali", "WS03", "192.168.100.23",
                    "high", 100106, "Logon at 02:13, outside the baseline hours"));

    private static final List<WazuhEvent> LIVE = List.of(
            new WazuhEvent("12:42:08", 4624, "Successful logon", "s.karim", "WS02", "192.168.100.22",
                    "info", 100104, "Logon type 2"),
            new WazuhEvent("12:42:02", 4769, "Kerberos service ticket", "svc-web", "DC01", "192.168.100.22",
                    "info", 100102, "AES256 ticket, expected"),
            new WazuhEvent("12:41:49", 4624, "Successful logon", "y.alaoui", "WS01", "192.168.100.21",
                    "info", 100104, "Logon type 2"),
            new WazuhEvent("12:41:30", 4625, "Failed logon", "n.fassi", "WS03", "192.168.100.23",
                    "low", 100101, "Bad password, single attempt"),
            new WazuhEvent("12:41:12", 1, "Sysmon process create", "svc-deploy", "WS01", "192.168.100.21",
                    "info", 100110, "powershell.exe -File deploy.ps1"),
            new WazuhEvent("12:40:58", 4624, "Successful logon", "l.haddad", "WS01", "192.168.100.21",
                    "info", 100104, "Logon type 2"),
            new WazuhEvent("12:40:41", 4634, "Logoff", "a.bennani", "WS01", "192.168.100.21",
                    "info", 100107, "Session closed"),
            new WazuhEvent("12:40:22", 3, "Sysmon network connect", "svc-sql", "WS02", "192.168.100.22",
                    "info", 100111, "tcp 1433 to DC01"));

    @Override
    public List<Sensor> sensors() {
        return SENSORS;
    }

    @Override
    public List<WazuhEvent> recentEvents() {
        return EVENTS;
    }

    @Override
    public List<WazuhEvent> liveStream() {
        return LIVE;
    }

    @Override
    public List<String[]> streamRows() {
        return List.of(
                new String[]{"10:20:41", "L12", "4769", "Kerberos TGS \u00b7 RC4 (0x17)",
                        "svc-sql", "SS", "DC01"},
                new String[]{"10:02:19", "L10", "4625", "Failed logon \u00d758 \u00b7 1 source",
                        "many accounts", "MA", "DC01"},
                new String[]{"09:58:02", "L5", "4624", "Network logon", "john.doe", "JD", "WS02"},
                new String[]{"09:57:40", "L3", "4624", "Interactive logon", "a.benali", "AB", "WS01"},
                new String[]{"09:55:12", "L3", "4769", "Kerberos TGS \u00b7 AES", "k.idrissi", "KI", "DC01"},
                new String[]{"02:13:08", "L8", "4624", "Logon at unusual hour", "m.ouali", "MO", "WS03"});
    }

    @Override
    public List<String[]> eventsById() {
        return List.of(
                new String[]{"4624 successful logon", "3120"},
                new String[]{"4769 Kerberos ticket", "1840"},
                new String[]{"4625 failed logon", "212"},
                new String[]{"Sysmon (all)", "5410"});
    }

    @Override
    public List<String[]> streamKpis() {
        return List.of(
                new String[]{"Events / hour", "1 240", "", "Wazuh \u00b7 4 agents"},
                new String[]{"High level (\u2265 10)", "3", "+2", "last hour"},
                new String[]{"Accounts involved", "9", "", "last hour"},
                new String[]{"Ingestion lag", "1.4 s", "healthy", "Wazuh indexer \u2192 Sentinel"});
    }

    @Override
    public double[] eventsPerHour() {
        return new double[]{120, 148, 180, 210, 262, 330, 420, 352, 398, 436};
    }

    @Override
    public List<String[]> collectedEventTypes() {
        return List.of(
                new String[]{"4624", "Successful logon", "verified"},
                new String[]{"4625", "Failed logon", "verified"},
                new String[]{"4769", "Kerberos service ticket", "verified"},
                new String[]{"4768", "Kerberos TGT · for AS-REP", "to add"},
                new String[]{"Sysmon", "Process, network, logon", "verified"});
    }

    @Override
    public List<DataSourceInfo> dataSources() {
        return List.of(
                new DataSourceInfo("LDAP collector", "ldaps://dc01.lab.local:636", "Connected", "green"),
                new DataSourceInfo("Accounts script", "create-accounts.ps1 · 60 users", "Imported", "blue"),
                new DataSourceInfo("Other SIEMs", "Splunk, Elastic…", "Later versions", "grey"));
    }

    @Override
    public String lastSync() {
        return Lab.SYNC_TIME;
    }

    @Override
    public String managerUrl() {
        return "https://wazuh.lab.local:55000";
    }

    @Override
    public String indexerUrl() {
        return "https://wazuh.lab.local:9200";
    }

    @Override
    public int agentsActive() {
        return Lab.AGENTS_ACTIVE;
    }

    @Override
    public int agentsTotal() {
        return Lab.AGENTS_TOTAL;
    }
}
