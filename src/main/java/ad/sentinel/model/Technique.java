package ad.sentinel.model;

/** A MITRE ATT&CK technique as the lab uses it. */
public record Technique(String id, String name, String tactic, String status, int detections,
                        String coverage, String note) {
}
