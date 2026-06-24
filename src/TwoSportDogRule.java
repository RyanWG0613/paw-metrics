import java.util.HashSet;
import java.util.Set;

/**
 * Unlocks when a dog has logged records in at least two different sports.
 */
public class TwoSportDogRule implements AchievementRule {

    private static final int TARGET_SPORTS = 2;

    @Override
    public AchievementType getType() {
        return AchievementType.TWO_SPORT_DOG;
    }

    @Override
    public boolean isUnlocked(Dog dog) {
        return countSportsWithRecords(dog) >= TARGET_SPORTS;
    }

    @Override
    public AchievementProgress getProgress(Dog dog) {
        int current = countSportsWithRecords(dog);
        return new AchievementProgress(
                getType(),
                current,
                TARGET_SPORTS,
                current + " / " + TARGET_SPORTS + " sports logged"
        );
    }

    private int countSportsWithRecords(Dog dog) {
        Set<SportType> sports = new HashSet<>();
        for (PerformanceRecord record : dog.getListOfRecords()) {
            sports.add(record.getSportType());
        }
        return sports.size();
    }
}
