/**
 * Progress toward an locked achievement badge.
 */
public class AchievementProgress {

    private final AchievementType type;
    private final double currentValue;
    private final double targetValue;
    private final String progressLabel;

    public AchievementProgress(
            AchievementType type,
            double currentValue,
            double targetValue,
            String progressLabel
    ) {
        this.type = type;
        this.currentValue = currentValue;
        this.targetValue = targetValue;
        this.progressLabel = progressLabel;
    }

    public AchievementType getType() {
        return type;
    }

    public double getPercent() {
        if (targetValue <= 0) {
            return 0;
        }
        return Math.max(0, Math.min(100, (currentValue / targetValue) * 100));
    }

    public String getProgressLabel() {
        return progressLabel;
    }

    public String getTitle() {
        return type.getTitle();
    }
}
