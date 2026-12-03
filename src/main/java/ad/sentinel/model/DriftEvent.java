package ad.sentinel.model;

/** A privilege change over time. */
public record DriftEvent(String time, String account, String change, String group,
                         String actor, String risk, boolean reverted) {
}
