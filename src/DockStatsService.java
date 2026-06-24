import java.util.ArrayList;
import java.util.List;

/**
 * Stats helpers for dock diving records grouped by NADD discipline.
 */
public final class DockStatsService {

    private DockStatsService() {}

    public static List<PerformanceRecord> getRecords(Dog dog, DockDiscipline discipline) {
        List<PerformanceRecord> records = new ArrayList<>();

        for (PerformanceRecord record : dog.getListOfRecords()) {
            if (record.getSportType() == SportType.DOCK_DIVING && matchesDiscipline(record, discipline)) {
                records.add(record);
            }
        }

        return records;
    }

    public static PerformanceRecord getBestRecord(Dog dog, DockDiscipline discipline) {
        PerformanceRecord best = null;

        for (PerformanceRecord record : getRecords(dog, discipline)) {
            if (best == null || isBetter(record, best)) {
                best = record;
            }
        }

        return best;
    }

    public static double getAverageScore(Dog dog, DockDiscipline discipline) {
        List<PerformanceRecord> records = getRecords(dog, discipline);
        if (records.isEmpty()) {
            return 0;
        }

        double total = 0;
        for (PerformanceRecord record : records) {
            total += record.getScore();
        }

        return total / records.size();
    }

    public static int getRecordCount(Dog dog, DockDiscipline discipline) {
        return getRecords(dog, discipline).size();
    }

    public static boolean matchesDiscipline(PerformanceRecord record, DockDiscipline discipline) {
        if (discipline == null) {
            return true;
        }
        return record.getEffectiveDockDiscipline() == discipline;
    }

    public static boolean matchesDivision(PerformanceRecord record, DockDivision division) {
        if (division == null) {
            return true;
        }
        if (record.getSportType() != SportType.DOCK_DIVING) {
            return false;
        }

        DockDivision stored = record.getDockDivision();
        return stored != null && stored != DockDivision.UNSPECIFIED && stored == division;
    }

    public static boolean isBetter(PerformanceRecord candidate, PerformanceRecord currentBest) {
        DockDiscipline discipline = candidate.getEffectiveDockDiscipline();
        if (discipline.isHigherIsBetter()) {
            return candidate.getScore() > currentBest.getScore();
        }
        return candidate.getScore() < currentBest.getScore();
    }
}
