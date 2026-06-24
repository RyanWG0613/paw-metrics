public class FiveEventsRule implements AchievementRule {

    @Override
    public AchievementType getType() {
        return AchievementType.FIVE_EVENTS;
    }

    @Override
    public boolean isUnlocked(Dog dog) {
        return dog.getRecordCount() >= 5;
    }

    @Override
    public AchievementProgress getProgress(Dog dog) {
        int current = dog.getRecordCount();
        return new AchievementProgress(
                getType(),
                current,
                5,
                current + " / 5 events logged"
        );
    }
}
