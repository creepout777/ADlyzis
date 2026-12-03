package ad.sentinel.model;

/** A honey account or honey group in the deception lab. */
public record Decoy(String name, String kind, String placed, String state, int touches,
                    String lastTouch, String note) {
}
