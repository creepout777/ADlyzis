package ad.sentinel.model;

/** The signed-in analyst shown in the sidebar. */
public record SessionUser(String displayName, String account, String tier, String role) {

    public String accountLine() {
        return account + " · " + tier;
    }
}
