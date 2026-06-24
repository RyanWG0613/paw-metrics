import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * A group of performance records from the same trial or event.
 */
public class TrialGroup {

    private final String groupKey;
    private final String eventName;
    private final String location;
    private final List<PerformanceRecord> records;

    public TrialGroup(String groupKey, String eventName, String location, List<PerformanceRecord> records) {
        this.groupKey = groupKey;
        this.eventName = eventName;
        this.location = location != null ? location : "";
        this.records = new ArrayList<>(records);
        this.records.sort(Comparator.comparing(PerformanceRecord::getDate).reversed());
    }

    public String getGroupKey() {
        return groupKey;
    }

    public String getEventName() {
        return eventName;
    }

    public String getLocation() {
        return location;
    }

    public List<PerformanceRecord> getRecords() {
        return new ArrayList<>(records);
    }

    public int getRecordCount() {
        return records.size();
    }

    public String getDateRangeLabel() {
        if (records.isEmpty()) {
            return "";
        }

        String earliest = records.stream()
                .map(PerformanceRecord::getDate)
                .min(String::compareTo)
                .orElse("");
        String latest = records.stream()
                .map(PerformanceRecord::getDate)
                .max(String::compareTo)
                .orElse("");

        if (earliest.equals(latest)) {
            return earliest;
        }
        return earliest + " – " + latest;
    }

    public PerformanceRecord getHighlightRecord() {
        List<PerformanceRecord> highlights = getBestRecordsBySport();
        return highlights.isEmpty() ? null : highlights.get(0);
    }

    public List<PerformanceRecord> getBestRecordsBySport() {
        Map<SportType, PerformanceRecord> bestBySport = new HashMap<>();

        for (PerformanceRecord record : records) {
            if (record.getSportType() == SportType.DOCK_DIVING) {
                continue;
            }
            PerformanceRecord current = bestBySport.get(record.getSportType());
            if (current == null || isBetter(record, current)) {
                bestBySport.put(record.getSportType(), record);
            }
        }

        List<PerformanceRecord> highlights = new ArrayList<>(bestBySport.values());
        highlights.addAll(getBestRecordsByDockDiscipline());
        highlights.sort(Comparator.comparing(record -> record.getSportType().getDisplayName()));
        return highlights;
    }

    public List<PerformanceRecord> getBestRecordsByDockDiscipline() {
        Map<DockDiscipline, PerformanceRecord> bestByDiscipline = new HashMap<>();

        for (PerformanceRecord record : records) {
            if (record.getSportType() != SportType.DOCK_DIVING) {
                continue;
            }

            DockDiscipline discipline = record.getEffectiveDockDiscipline();
            PerformanceRecord current = bestByDiscipline.get(discipline);
            if (current == null || DockStatsService.isBetter(record, current)) {
                bestByDiscipline.put(discipline, record);
            }
        }

        List<PerformanceRecord> highlights = new ArrayList<>(bestByDiscipline.values());
        highlights.sort(Comparator.comparing(record -> record.getEffectiveDockDiscipline().getDisplayName()));
        return highlights;
    }

    public long getPracticeCount() {
        return records.stream()
                .filter(record -> record.getSessionType() == RecordSessionType.PRACTICE)
                .count();
    }

    public long getCompetitionCount() {
        return records.stream()
                .filter(record -> record.getSessionType() == RecordSessionType.COMPETITION)
                .count();
    }

    private boolean isBetter(PerformanceRecord candidate, PerformanceRecord current) {
        SportType sport = candidate.getSportType();
        if (current.getSportType() != sport) {
            return false;
        }

        if (sport.isHigherIsBetter()) {
            return candidate.getScore() > current.getScore();
        }
        return candidate.getScore() < current.getScore();
    }
}
