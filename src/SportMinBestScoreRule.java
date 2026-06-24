/**
 * Unlocks when a dog's best score in a sport reaches a minimum threshold.
 */
public class SportMinBestScoreRule implements AchievementRule {

    private final AchievementType type;
    private final SportType sport;
    private final double minScore;
    private final String unitSuffix;
    private final DockDiscipline dockDiscipline;

    public SportMinBestScoreRule(AchievementType type, SportType sport, double minScore, String unitSuffix) {
        this(type, sport, minScore, unitSuffix, null);
    }

    public SportMinBestScoreRule(
            AchievementType type,
            SportType sport,
            double minScore,
            String unitSuffix,
            DockDiscipline dockDiscipline
    ) {
        this.type = type;
        this.sport = sport;
        this.minScore = minScore;
        this.unitSuffix = unitSuffix;
        this.dockDiscipline = dockDiscipline;
    }

    @Override
    public AchievementType getType() {
        return type;
    }

    @Override
    public boolean isUnlocked(Dog dog) {
        PerformanceRecord best = getBestRecord(dog);
        return best != null && best.getScore() >= minScore;
    }

    @Override
    public AchievementProgress getProgress(Dog dog) {
        PerformanceRecord best = getBestRecord(dog);
        double current = best == null ? 0 : best.getScore();
        return new AchievementProgress(
                type,
                current,
                minScore,
                formatScore(current) + " / " + formatScore(minScore) + " " + unitSuffix + " best"
        );
    }

    private PerformanceRecord getBestRecord(Dog dog) {
        if (sport == SportType.DOCK_DIVING && dockDiscipline != null) {
            return DockStatsService.getBestRecord(dog, dockDiscipline);
        }
        return dog.getBestRecord(sport);
    }

    private String formatScore(double score) {
        if (score == (long) score) {
            return String.valueOf((long) score);
        }
        return String.format("%.1f", score);
    }
}
