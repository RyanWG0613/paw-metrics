/**
 * NADD competition divisions for dock diving dogs.
 */
public enum DockDivision {

    NOVICE("Novice"),
    JUNIOR("Junior"),
    SENIOR("Senior"),
    MASTER("Master"),
    ELITE("Elite"),
    UNSPECIFIED("Unspecified");

    private final String displayName;

    DockDivision(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    public static DockDivision[] selectableValues() {
        return new DockDivision[] {NOVICE, JUNIOR, SENIOR, MASTER, ELITE};
    }

    public static DockDivision fromName(String value) {
        if (value == null || value.isBlank()) {
            return UNSPECIFIED;
        }

        for (DockDivision division : values()) {
            if (division.name().equalsIgnoreCase(value.trim())
                    || division.displayName.equalsIgnoreCase(value.trim())) {
                return division;
            }
        }

        return UNSPECIFIED;
    }

    @Override
    public String toString() {
        return displayName;
    }
}
