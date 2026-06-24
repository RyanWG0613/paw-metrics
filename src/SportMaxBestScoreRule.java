/**
 * Unlocks when a dog's best time in a sport is at or below a target (lower is better).
 */
public class SportMaxBestScoreRule implements AchievementRule {

    private final AchievementType type;
    private final SportType sport;
    private final double maxScore;
    private final String unitSuffix;
    private final DockDiscipline dockDiscipline;

    public SportMaxBestScoreRule(AchievementType type, SportType sport, double maxScore, String unitSuffix) {
        this(type, sport, maxScore, unitSuffix, null);
    }

    public SportMaxBestScoreRule(
            AchievementType type,
            SportType sport,
            double maxScore,
            String unitSuffix,
            DockDiscipline dockDiscipline
    ) {
        this.type = type;
        this.sport = sport;
        this.maxScore = maxScore;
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
        return best != null && best.getScore() <= maxScore;
    }

    @Override
    public AchievementProgress getProgress(Dog dog) {
        PerformanceRecord best = getBestRecord(dog);
        if (best == null) {
            return new AchievementProgress(
                    type,
                    0,
                    maxScore,
                    "No best time yet — target under " + formatScore(maxScore) + " " + unitSuffix
            );
        }

        double current = best.getScore();
        if (current <= maxScore) {
            return new AchievementProgress(
                    type,
                    maxScore,
                    maxScore,
                    formatScore(current) + " " + unitSuffix + " best — target under " + formatScore(maxScore) + " " + unitSuffix
            );
        }

        double progressValue = Math.min(maxScore, Math.max(0, (2 * maxScore) - current));
        return new AchievementProgress(
                type,
                progressValue,
                maxScore,
                formatScore(current) + " " + unitSuffix + " best — target under " + formatScore(maxScore) + " " + unitSuffix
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
