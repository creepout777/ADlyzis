package ad.sentinel.model;

/** A domain machine (or the unmonitored Kali attacker). */
public record Host(String name, String ip, String os, String ram, String role, String agentId,
                   String agentStatus, boolean sysmon, boolean monitored, int risk,
                   String lastSeen, String lastUser, int logons, int failedLogons,
                   String[] notes) {
}
