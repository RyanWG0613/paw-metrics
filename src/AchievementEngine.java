import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Checks achievement rules and creates earned Achievement instances on a Dog.
 */
public class AchievementEngine {

    public List<Achievement> evaluateAfterRecordAdded(Dog dog, PerformanceRecord record) {
        List<Achievement> newlyUnlocked = new ArrayList<>();

        for (AchievementRule rule : AchievementCatalog.getRules()) {
            if (hasAchievement(dog, rule.getType())) {
                continue;
            }

            if (rule.isUnlockedAfterRecord(dog, record)) {
                Achievement achievement = buildAchievement(rule.getType(), record.getDate());
                dog.addAchievement(achievement);
                newlyUnlocked.add(achievement);
            }
        }

        return newlyUnlocked;
    }

    public void recalculateAchievements(Dog dog) {
        dog.clearAchievements();

        for (AchievementRule rule : AchievementCatalog.getRules()) {
            if (rule.isUnlocked(dog)) {
                dog.addAchievement(buildAchievement(rule.getType(), today()));
            }
        }
    }

    /** Adds newly eligible achievements without removing ones already earned. */
    public boolean syncMissingAchievements(Dog dog) {
        return !evaluateMissingAchievements(dog).isEmpty();
    }

    public List<Achievement> evaluateMissingAchievements(Dog dog) {
        List<Achievement> newlyUnlocked = new ArrayList<>();

        for (AchievementRule rule : AchievementCatalog.getRules()) {
            if (hasAchievement(dog, rule.getType())) {
                continue;
            }

            if (rule.isUnlocked(dog)) {
                Achievement achievement = buildAchievement(rule.getType(), today());
                dog.addAchievement(achievement);
                newlyUnlocked.add(achievement);
            }
        }

        return newlyUnlocked;
    }

    public boolean hasAchievement(Dog dog, AchievementType type) {
        for (Achievement earned : dog.getListOfAchievements()) {
            if (matchesType(earned, type)) {
                return true;
            }
        }
        return false;
    }

    public int getEarnedCount(Dog dog) {
        return dog.getAchievementCount();
    }

    private Achievement buildAchievement(AchievementType type, String dateEarned) {
        String date = (dateEarned == null || dateEarned.isBlank()) ? today() : dateEarned.trim();
        return new Achievement(
                type.getId(),
                type.getTitle(),
                type.getDescription(),
                date,
                type.getSportType()
        );
    }

    private boolean matchesType(Achievement earned, AchievementType type) {
        if (type.getId().equals(earned.getAchievementId())) {
            return true;
        }

        // Support older save files that only stored title text.
        if (earned.getAchievementId() == null || earned.getAchievementId().isBlank()) {
            return type.getTitle().equals(earned.getTitle());
        }

        return false;
    }

    private String today() {
        return LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE);
    }
}
