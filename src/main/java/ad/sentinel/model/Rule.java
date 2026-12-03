package ad.sentinel.model;

/** A custom Wazuh rule (IDs 100100+). */
public record Rule(String id, String level, String title, String description, String technique,
                   int fired, boolean enabled, String condition) {
}
