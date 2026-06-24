/**
 * Unlocks when a dog logs enough records in one sport.
 */
public class SportRecordCountRule implements AchievementRule {

    private final AchievementType type;
    private final SportType sport;
    private final int targetCount;
    private final String unitLabel;
    private final DockDiscipline dockDiscipline;

    public SportRecordCountRule(AchievementType type, SportType sport, int targetCount, String unitLabel) {
        this(type, sport, targetCount, unitLabel, null);
    }

    public SportRecordCountRule(
            AchievementType type,
            SportType sport,
            int targetCount,
            String unitLabel,
            DockDiscipline dockDiscipline
    ) {
        this.type = type;
        this.sport = sport;
        this.targetCount = targetCount;
        this.unitLabel = unitLabel;
        this.dockDiscipline = dockDiscipline;
    }

    @Override
    public AchievementType getType() {
        return type;
    }

    @Override
    public boolean isUnlocked(Dog dog) {
        return countRecords(dog) >= targetCount;
    }

    @Override
    public AchievementProgress getProgress(Dog dog) {
        int current = countRecords(dog);
        String unit = current == 1 && targetCount == 1 ? unitLabel : pluralize(unitLabel);
        return new AchievementProgress(
                type,
                current,
                targetCount,
                current + " / " + targetCount + " " + unit
        );
    }

    private int countRecords(Dog dog) {
        if (sport == SportType.DOCK_DIVING && dockDiscipline != null) {
            return DockStatsService.getRecordCount(dog, dockDiscipline);
        }
        return dog.getRecordsBySport(sport).size();
    }

    private String pluralize(String label) {
        if (label.endsWith("s")) {
            return label;
        }
        return label + "s";
    }
}
