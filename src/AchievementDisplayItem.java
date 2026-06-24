/**
 * One achievement row for profile display, with sort order by progress.
 */
public class AchievementDisplayItem {

    private final AchievementType type;
    private final boolean earned;
    private final Achievement earnedAchievement;
    private final AchievementProgress progress;
    private final double sortPercent;

    public AchievementDisplayItem(
            AchievementType type,
            boolean earned,
            Achievement earnedAchievement,
            AchievementProgress progress,
            double sortPercent
    ) {
        this.type = type;
        this.earned = earned;
        this.earnedAchievement = earnedAchievement;
        this.progress = progress;
        this.sortPercent = sortPercent;
    }

    public AchievementType getType() {
        return type;
    }

    public boolean isEarned() {
        return earned;
    }

    public Achievement getEarnedAchievement() {
        return earnedAchievement;
    }

    public AchievementProgress getProgress() {
        return progress;
    }

    public double getSortPercent() {
        return sortPercent;
    }
}
