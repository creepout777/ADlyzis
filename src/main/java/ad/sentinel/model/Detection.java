package ad.sentinel.model;

/** A detection raised by the model, by a Wazuh rule, or by both. */
public record Detection(String id, String time, String title, String account, String host,
                        String technique, String severity, String source, double confidence,
                        int ruleId, String status, String detail) {
}
