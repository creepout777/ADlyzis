package ad.sentinel.model;

/** One turn in the AI investigation assistant transcript. */
public record ChatTurn(String role, String text, String[] citations) {
}
