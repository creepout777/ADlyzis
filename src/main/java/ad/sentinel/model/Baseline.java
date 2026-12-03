package ad.sentinel.model;

/** Per-account behaviour baseline used by the model. */
public record Baseline(String account, double[] hourly, double[] today, String usualHours,
                       String usualHosts, double deviation, String verdict) {
}
