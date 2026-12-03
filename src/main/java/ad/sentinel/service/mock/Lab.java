package ad.sentinel.service.mock;

/**
 * The canonical lab dataset from CLAUDE.md, in one place: every screen reads its
 * numbers from here, so the figures agree wherever they appear.
 */
public final class Lab {

    private Lab() {
    }

    /* ---- domain ---- */
    public static final String DOMAIN = "lab.local";
    public static final String DOMAIN_UPPER = "LAB.LOCAL";
    public static final String NETWORK = "192.168.100.0/24";
    public static final String DC = "DC01";
    public static final String DC_IP = "192.168.100.10";
    public static final String KALI_IP = "192.168.100.50";
    public static final String SUBNET = "192.168.100.0/24";
    public static final String SYNC_TIME = "12:42:08";

    /* ---- counts ---- */
    public static final int IDENTITIES = 72;
    public static final int USERS = 60;
    public static final int SERVICE_ACCOUNTS = 4;
    public static final int MACHINES = 4;
    public static final int AD_OBJECTS = 96;
    public static final int AGENTS_ACTIVE = 4;
    public static final int AGENTS_TOTAL = 4;
    public static final int HIGH_RISK = 5;
    public static final int OPEN_INCIDENTS = 2;
    public static final int PATHS_TO_TIER0 = 5;
    public static final int CRITICAL_PATHS = 3;
    public static final int BLAST_RADIUS_OBJECTS = 13;

    /** critical, high, medium, low. */
    public static final int[] RISK_DISTRIBUTION = {2, 3, 12, 55};

    /* ---- attack times (lab steps S5 and S6) ---- */
    public static final String T_SPRAY = "10:02:14";
    public static final String T_KERBEROAST = "10:20:40";
    public static final String T_ASREP = "10:35:05";
    public static final String T_UNUSUAL_HOUR = "02:13:08";

    /* ---- detection quality ---- */
    public static final double MODEL_F1 = 0.91;
    public static final double RULES_F1 = 0.78;
}
