public class FirstCompetitionRule implements AchievementRule {

    @Override
    public AchievementType getType() {
        return AchievementType.FIRST_COMPETITION;
    }

    @Override
    public boolean isUnlocked(Dog dog) {
        return dog.getRecordCount() >= 1;
    }

    @Override
    public AchievementProgress getProgress(Dog dog) {
        int current = dog.getRecordCount();
        return new AchievementProgress(
                getType(),
                Math.min(current, 1),
                1,
                current + " / 1 event logged"
        );
    }
}
