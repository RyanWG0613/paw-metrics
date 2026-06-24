/**
 * NADD-style dock diving disciplines tracked under {@link SportType#DOCK_DIVING}.
 */
public enum DockDiscipline {

    DISTANCE("Distance Jump", "ft", true),
    AIR_RETRIEVE("Air Retrieve", "ft", true),
    VERTICAL("Vertical", "ft", true),
    HYDRO_DASH("Hydro Dash", "sec", false),
    UNSPECIFIED("Unspecified", "ft", true);

    private final String displayName;
    private final String unit;
    private final boolean higherIsBetter;

    DockDiscipline(String displayName, String unit, boolean higherIsBetter) {
        this.displayName = displayName;
        this.unit = unit;
        this.higherIsBetter = higherIsBetter;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getUnit() {
        return unit;
    }

    public boolean isHigherIsBetter() {
        return higherIsBetter;
    }

    /** Disciplines users can pick when logging a new dock run. */
    public static DockDiscipline[] selectableValues() {
        return new DockDiscipline[] {DISTANCE, AIR_RETRIEVE, VERTICAL, HYDRO_DASH};
    }

    public static DockDiscipline fromName(String value) {
        if (value == null || value.isBlank()) {
            return UNSPECIFIED;
        }

        for (DockDiscipline discipline : values()) {
            if (discipline.name().equalsIgnoreCase(value.trim())
                    || discipline.displayName.equalsIgnoreCase(value.trim())) {
                return discipline;
            }
        }

        return UNSPECIFIED;
    }

    @Override
    public String toString() {
        return displayName;
    }
}
