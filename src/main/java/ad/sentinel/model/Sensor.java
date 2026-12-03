package ad.sentinel.model;

/** A Wazuh agent plus its Sysmon state. */
public record Sensor(String agentId, String host, String ip, String version, String status,
                     String lastKeepAlive, boolean sysmon, int eventsPerMin, String[] channels) {
}
