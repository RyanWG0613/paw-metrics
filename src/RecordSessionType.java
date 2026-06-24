/**
 * Whether a logged run happened at practice or a competition/trial.
 */
public enum RecordSessionType {

    PRACTICE("Practice"),
    COMPETITION("Competition");

    private final String displayName;

    RecordSessionType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    @Override
    public String toString() {
        return displayName;
    }
}
