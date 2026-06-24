import java.awt.Color;

/**
 * Current activity status for a dog profile.
 */
public enum DogStatus {

    ACTIVE(
            "Active",
            new Color(36, 125, 78),
            new Color(240, 246, 242),
            new Color(82, 225, 132),
            true
    ),
    RETIRED(
            "Retired",
            new Color(70, 95, 140),
            new Color(238, 242, 250),
            new Color(96, 130, 182),
            true
    ),
    ON_BREAK(
            "On Break",
            new Color(168, 108, 28),
            new Color(255, 246, 232),
            new Color(232, 162, 58),
            true
    ),
    RAINBOW_BRIDGE(
            "Rainbow Bridge",
            new Color(120, 90, 150),
            new Color(245, 240, 252),
            new Color(175, 145, 210),
            false
    );

    private final String displayName;
    private final Color textColor;
    private final Color pillBackground;
    private final Color indicatorColor;
    private final boolean animatedIndicator;

    DogStatus(
            String displayName,
            Color textColor,
            Color pillBackground,
            Color indicatorColor,
            boolean animatedIndicator
    ) {
        this.displayName = displayName;
        this.textColor = textColor;
        this.pillBackground = pillBackground;
        this.indicatorColor = indicatorColor;
        this.animatedIndicator = animatedIndicator;
    }

    public String getDisplayName() {
        return displayName;
    }

    public Color getTextColor() {
        return textColor;
    }

    public Color getPillBackground() {
        return pillBackground;
    }

    public Color getIndicatorColor() {
        return indicatorColor;
    }

    public boolean isAnimatedIndicator() {
        return animatedIndicator;
    }

    public static DogStatus fromName(String value) {
        if (value == null || value.isBlank()) {
            return ACTIVE;
        }

        for (DogStatus status : values()) {
            if (status.name().equalsIgnoreCase(value.trim())
                    || status.displayName.equalsIgnoreCase(value.trim())) {
                return status;
            }
        }

        return ACTIVE;
    }

    @Override
    public String toString() {
        return displayName;
    }
}
