/**
 * Unlocks when a dog completes enough user-defined goals.
 */
public class GoalCountRule implements AchievementRule {

    private final AchievementType type;
    private final int targetCount;

    public GoalCountRule(AchievementType type, int targetCount) {
        this.type = type;
        this.targetCount = targetCount;
    }

    @Override
    public AchievementType getType() {
        return type;
    }

    @Override
    public boolean isUnlocked(Dog dog) {
        return countCompletedGoals(dog) >= targetCount;
    }

    @Override
    public AchievementProgress getProgress(Dog dog) {
        int current = countCompletedGoals(dog);
        String label = current == 1 && targetCount == 1
                ? current + " / " + targetCount + " goal completed"
                : current + " / " + targetCount + " goals completed";
        return new AchievementProgress(type, current, targetCount, label);
    }

    static int countCompletedGoals(Dog dog) {
        int count = 0;
        for (Goal goal : dog.getGoals()) {
            if (goal.isCompleted()) {
                count++;
            }
        }
        return count;
    }
}
