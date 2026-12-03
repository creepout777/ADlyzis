package ad.sentinel.model;

/** An AD account: user, service account, admin or computer account. */
public record Identity(String name, String displayName, String kind, String ou, int risk,
                       String riskBand, String reason, String lastLogon, String lastHost,
                       boolean enabled, boolean kerberoastable, boolean noPreAuth,
                       String[] groups, String spn, String encryption, String created,
                       String pwdLastSet, int sessions) {

    public String initials() {
        String[] parts = name.split("[.-]");
        if (parts.length >= 2 && !parts[0].isEmpty() && !parts[1].isEmpty()) {
            return (parts[0].charAt(0) + "" + parts[1].charAt(0)).toUpperCase();
        }
        return name.substring(0, Math.min(2, name.length())).toUpperCase();
    }
}
