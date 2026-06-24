/**
 * Season-over-season stats for dashboard comparison.
 */
public class SeasonComparisonResult {

    private final int currentYear;
    private final int previousYear;
    private final SportType sportFilter;
    private final int currentRecordCount;
    private final int previousRecordCount;
    private final PerformanceRecord currentBest;
    private final PerformanceRecord previousBest;
    private final double currentAverage;
    private final double previousAverage;

    public SeasonComparisonResult(
            int currentYear,
            int previousYear,
            SportType sportFilter,
            int currentRecordCount,
            int previousRecordCount,
            PerformanceRecord currentBest,
            PerformanceRecord previousBest,
            double currentAverage,
            double previousAverage
    ) {
        this.currentYear = currentYear;
        this.previousYear = previousYear;
        this.sportFilter = sportFilter;
        this.currentRecordCount = currentRecordCount;
        this.previousRecordCount = previousRecordCount;
        this.currentBest = currentBest;
        this.previousBest = previousBest;
        this.currentAverage = currentAverage;
        this.previousAverage = previousAverage;
    }

    public int getCurrentYear() {
        return currentYear;
    }

    public int getPreviousYear() {
        return previousYear;
    }

    public SportType getSportFilter() {
        return sportFilter;
    }

    public int getCurrentRecordCount() {
        return currentRecordCount;
    }

    public int getPreviousRecordCount() {
        return previousRecordCount;
    }

    public int getRecordCountDelta() {
        return currentRecordCount - previousRecordCount;
    }

    public PerformanceRecord getCurrentBest() {
        return currentBest;
    }

    public PerformanceRecord getPreviousBest() {
        return previousBest;
    }

    public Double getBestDelta() {
        if (sportFilter == null || currentBest == null || previousBest == null) {
            return null;
        }

        if (sportFilter.isHigherIsBetter()) {
            return currentBest.getScore() - previousBest.getScore();
        }
        return previousBest.getScore() - currentBest.getScore();
    }

    public double getCurrentAverage() {
        return currentAverage;
    }

    public double getPreviousAverage() {
        return previousAverage;
    }

    public Double getAverageDelta() {
        if (sportFilter == null || currentAverage == 0 || previousAverage == 0) {
            if (sportFilter != null && (currentAverage > 0 || previousAverage > 0)) {
                return currentAverage - previousAverage;
            }
            return null;
        }
        return currentAverage - previousAverage;
    }

    public boolean hasPreviousSeasonData() {
        return previousRecordCount > 0;
    }

    public String getScopeLabel() {
        if (sportFilter == null) {
            return "All sports";
        }
        return sportFilter.getDisplayName();
    }
}
