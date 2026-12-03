package ad.sentinel.model;

/** One Wazuh / Windows security event. */
public record WazuhEvent(String time, int eventId, String name, String account, String host,
                         String source, String severity, int ruleId, String detail) {
}
