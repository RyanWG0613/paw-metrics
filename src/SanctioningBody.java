/**
 * Legacy enum kept for older saved data and backup import compatibility.
 */
public enum SanctioningBody {

    NADD("NADD"),
    OTHER("Other"),
    UNSPECIFIED("Unspecified");

    private final String displayName;

    SanctioningBody(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    public static SanctioningBody fromName(String value) {
        if (value == null || value.isBlank()) {
            return UNSPECIFIED;
        }

        for (SanctioningBody body : values()) {
            if (body.name().equalsIgnoreCase(value.trim())
                    || body.displayName.equalsIgnoreCase(value.trim())) {
                return body;
            }
        }

        return UNSPECIFIED;
    }

    @Override
    public String toString() {
        return displayName;
    }
}
