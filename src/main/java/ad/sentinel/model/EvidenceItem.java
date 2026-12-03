package ad.sentinel.model;

/** A file in the evidence vault. */
public record EvidenceItem(String id, String name, String kind, String size, String sha256,
                           String collected, String incident, String collector, String chain) {
}
