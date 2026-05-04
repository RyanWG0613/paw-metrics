/*
 * @author Ryan Gordon
 * @version 03/24/2026
 *   This class should:
 *      Define the sports supported by the app
 *      Help decide how records are interpreted
 * */

public enum SportType {

    DOCK_DIVING("Dock Diving", "feet", true),
    FASTCAT("FastCAT", "mph", true),
    FLYBALL("Flyball", "seconds", false),
    AGILITY("Agility", "seconds", false),
    DISC("Disc", "points", true),
    BARN_HUNT("Barn Hunt", "points", true);

    private String displayName;
    private String unit;
    private boolean higherIsBetter;

    SportType(String displayName, String unit, boolean higherIsBetter) {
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

    @Override
    public String toString() {
        return displayName;
    }
}
