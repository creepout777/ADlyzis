package ad.sentinel.model;

/** A graph edge between two AD objects. */
public record Edge(String from, String to, String type, String kind, String note) {

    /** observed | theoretical | removed */
    public boolean observed() {
        return "observed".equals(kind);
    }
}
