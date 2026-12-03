package ad.sentinel.model;

/** A generated report. */
public record Report(String id, String title, String kind, String period, String created,
                     String author, String status, String size, String[] sections) {
}
