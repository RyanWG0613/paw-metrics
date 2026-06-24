/**
 * One unlock rule for a single achievement type.
 */
public interface AchievementRule {

    AchievementType getType();

    /** Used when rebuilding all achievements from current dog data. */
    boolean isUnlocked(Dog dog);

    /** Used right after a new record is saved. Default falls back to isUnlocked. */
    default boolean isUnlockedAfterRecord(Dog dog, PerformanceRecord record) {
        return isUnlocked(dog);
    }

    /** Returns progress toward this badge, or null if not trackable. */
    default AchievementProgress getProgress(Dog dog) {
        return null;
    }
}
