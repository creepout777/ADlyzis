package ad.sentinel.model;

import java.util.List;

/** A path from an identity to Tier 0, observed or theoretical. */
public record AttackPath(String id, String label, String kind, int hops, int risk,
                         List<String> nodes, List<String> edgeTypes, String fix, String note,
                         String detected) {
}
