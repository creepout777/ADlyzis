package ad.sentinel.model;

/** An investigation case. */
public record Incident(String id, String title, String severity, String status, String owner,
                       String opened, String updated, String account, String host,
                       int detections, int evidence, String summary, String[] tags) {
}
