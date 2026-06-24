import java.util.HashMap;
import java.util.Map;

/**
 * Unlocks when a dog logs at least three records in a single calendar year.
 */
public class SeasonStarterRule implements AchievementRule {

    private static final int TARGET_RECORDS = 3;

    @Override
    public AchievementType getType() {
        return AchievementType.SEASON_STARTER;
    }

    @Override
    public boolean isUnlocked(Dog dog) {
        return getBestYearCount(dog) >= TARGET_RECORDS;
    }

    @Override
    public AchievementProgress getProgress(Dog dog) {
        int current = getBestYearCount(dog);
        return new AchievementProgress(
                getType(),
                current,
                TARGET_RECORDS,
                current + " / " + TARGET_RECORDS + " records in one season"
        );
    }

    private int getBestYearCount(Dog dog) {
        Map<Integer, Integer> countsByYear = new HashMap<>();

        for (PerformanceRecord record : dog.getListOfRecords()) {
            int year = RecordFilterUtil.extractYear(record.getDate());
            if (year <= 0) {
                continue;
            }
            countsByYear.merge(year, 1, Integer::sum);
        }

        int best = 0;
        for (int count : countsByYear.values()) {
            best = Math.max(best, count);
        }
        return best;
    }
}
