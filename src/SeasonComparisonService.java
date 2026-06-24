import java.util.List;

/**
 * Compares one season's stats against the prior season.
 */
public class SeasonComparisonService {

    private final StatsCalculator statsCalculator = new StatsCalculator();

    public SeasonComparisonResult compare(Dog dog, SportType sportFilter, Integer selectedSeasonYear) {
        List<Integer> years = RecordFilterUtil.getAvailableYears(dog);
        if (years.isEmpty()) {
            return null;
        }

        int currentYear = selectedSeasonYear != null ? selectedSeasonYear : years.get(0);
        int previousYear = currentYear - 1;

        List<PerformanceRecord> currentRecords = RecordFilterUtil.filterDogRecords(dog, sportFilter, currentYear, null);
        List<PerformanceRecord> previousRecords = RecordFilterUtil.filterDogRecords(dog, sportFilter, previousYear, null);

        if (currentRecords.isEmpty() && previousRecords.isEmpty()) {
            return null;
        }

        PerformanceRecord currentBest = sportFilter == null
                ? null
                : statsCalculator.getBestRecord(currentRecords, sportFilter);
        PerformanceRecord previousBest = sportFilter == null
                ? null
                : statsCalculator.getBestRecord(previousRecords, sportFilter);

        double currentAverage = sportFilter == null ? 0 : statsCalculator.getAverageScore(currentRecords, sportFilter);
        double previousAverage = sportFilter == null ? 0 : statsCalculator.getAverageScore(previousRecords, sportFilter);

        return new SeasonComparisonResult(
                currentYear,
                previousYear,
                sportFilter,
                currentRecords.size(),
                previousRecords.size(),
                currentBest,
                previousBest,
                currentAverage,
                previousAverage
        );
    }
}
