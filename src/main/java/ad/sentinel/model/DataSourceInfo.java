package ad.sentinel.model;

/** A configured connector on the Data Sources screen. */
public record DataSourceInfo(String name, String detail, String status, String tone) {
}
