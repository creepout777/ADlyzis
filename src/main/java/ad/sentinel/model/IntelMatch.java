package ad.sentinel.model;

/** A threat-intelligence match (offline feed snapshot). */
public record IntelMatch(String indicator, String type, String source, String confidence,
                         String firstSeen, String matchedOn, String note) {
}
