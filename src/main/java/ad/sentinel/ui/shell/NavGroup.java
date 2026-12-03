package ad.sentinel.ui.shell;

import ad.sentinel.ui.components.Icons;

/** The eight sidebar groups, in the order of the brief. */
public enum NavGroup {

    COMMAND("Command", Icons.CMD),
    DISCOVERY("Discovery", Icons.DISCOVERY),
    DETECTION("Detection", Icons.DETECTION),
    EXPOSURE("Exposure", Icons.EXPOSURE),
    INVESTIGATION("Investigation", Icons.INVESTIGATION),
    INTELLIGENCE("Intelligence", Icons.INTELLIGENCE),
    ADVANCED_LAB("Advanced Lab", Icons.LAB),
    MANAGEMENT("Management", Icons.MANAGEMENT);

    private final String label;
    private final String iconPath;

    NavGroup(String label, String iconPath) {
        this.label = label;
        this.iconPath = iconPath;
    }

    public String label() {
        return label;
    }

    public String iconPath() {
        return iconPath;
    }
}
