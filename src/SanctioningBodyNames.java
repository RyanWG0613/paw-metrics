/**
 * Normalizes custom sanctioning body names for storage and matching.
 */
public final class SanctioningBodyNames {

    public static final String UNSPECIFIED_LABEL = "Unspecified";

    private SanctioningBodyNames() {}

    public static String normalize(String value) {
        if (value == null) {
            return "";
        }
        return value.trim().replaceAll("\\s+", " ");
    }

    public static boolean matches(String left, String right) {
        return normalize(left).equalsIgnoreCase(normalize(right));
    }

    public static String findMatchingOption(java.util.List<String> options, String value) {
        String normalized = normalize(value);
        if (normalized.isEmpty()) {
            return "";
        }

        for (String option : options) {
            if (matches(option, normalized)) {
                return option;
            }
        }
        return "";
    }
}
