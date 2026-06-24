import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Simple current-calendar-year stats for the dashboard season card.
 */
public final class CurrentSeasonService {

    private CurrentSeasonService() {}

    public static int currentYear() {
        return LocalDate.now().getYear();
    }

    public static List<PerformanceRecord> seasonRecords(Dog dog) {
        int year = currentYear();
        List<PerformanceRecord> records = new ArrayList<>();
        for (PerformanceRecord record : dog.getListOfRecords()) {
            if (RecordFilterUtil.extractYear(record.getDate()) == year) {
                records.add(record);
            }
        }
        records.sort(Comparator.comparing(PerformanceRecord::getDate));
        return records;
    }

    public static SportType primarySport(Dog dog, List<PerformanceRecord> seasonRecords) {
        if (seasonRecords.isEmpty()) {
            return RecordFilterUtil.getSportWithMostRecords(dog);
        }

        Map<SportType, Integer> counts = new HashMap<>();
        for (PerformanceRecord record : seasonRecords) {
            counts.merge(record.getSportType(), 1, Integer::sum);
        }

        SportType bestSport = SportType.DOCK_DIVING;
        int bestCount = -1;
        for (Map.Entry<SportType, Integer> entry : counts.entrySet()) {
            if (entry.getValue() > bestCount) {
                bestCount = entry.getValue();
                bestSport = entry.getKey();
            }
        }
        return bestSport;
    }

    public static PerformanceRecord seasonBest(List<PerformanceRecord> seasonRecords, SportType sport) {
        StatsCalculator calculator = new StatsCalculator();
        List<PerformanceRecord> sportRecords = seasonRecords.stream()
                .filter(record -> record.getSportType() == sport)
                .toList();
        return calculator.getBestRecord(sportRecords, sport);
    }

    public static double seasonAverage(List<PerformanceRecord> seasonRecords, SportType sport) {
        StatsCalculator calculator = new StatsCalculator();
        List<PerformanceRecord> sportRecords = seasonRecords.stream()
                .filter(record -> record.getSportType() == sport)
                .toList();
        return calculator.getAverageScore(sportRecords, sport);
    }

    public static String formatSeasonScore(PerformanceRecord record) {
        if (record == null) {
            return "--";
        }
        if (record.getSportType() == SportType.DOCK_DIVING) {
            return DockScoreFormatter.formatRecordScore(record);
        }
        return DockScoreFormatter.formatPlainScore(record.getScore(), record.getUnit());
    }

    public static String formatSeasonAverage(double avg, SportType sport) {
        if (avg == 0) {
            return "--";
        }
        if (sport == SportType.DOCK_DIVING) {
            return DockScoreFormatter.formatFeetInches(avg);
        }
        return DockScoreFormatter.formatPlainScore(avg, sport.getUnit());
    }

    public static String buildImprovementLabel(List<PerformanceRecord> seasonRecords, SportType sport) {
        List<PerformanceRecord> sportRecords = seasonRecords.stream()
                .filter(record -> record.getSportType() == sport)
                .sorted(Comparator.comparing(PerformanceRecord::getDate))
                .toList();

        if (sportRecords.size() < 2) {
            return "Log another run to track improvement.";
        }

        PerformanceRecord first = sportRecords.get(0);
        PerformanceRecord latest = sportRecords.get(sportRecords.size() - 1);
        double delta = latest.getScore() - first.getScore();

        if (Math.abs(delta) < 0.0001) {
            return "Steady season — keep building momentum.";
        }

        boolean higherIsBetter = sport.isHigherIsBetter();
        boolean improved = higherIsBetter ? delta > 0 : delta < 0;
        String direction = improved ? "Improved" : "Change";
        String amount = formatDelta(Math.abs(delta), sport, first);

        if (improved) {
            return direction + " " + amount + " from first run to latest.";
        }
        return "Latest run: " + formatSeasonScore(latest) + " vs first " + formatSeasonScore(first) + ".";
    }

    private static String formatDelta(double amount, SportType sport, PerformanceRecord sample) {
        if (sport == SportType.DOCK_DIVING) {
            return DockScoreFormatter.formatFeetInches(amount);
        }
        String unit = sample.getUnit();
        return DockScoreFormatter.formatPlainScore(amount, unit);
    }
}
