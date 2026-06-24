import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Groups performance records into trials/events for history and recap export.
 */
public final class TrialGroupUtil {

    public static final String ALL_RECORDS_VIEW = "All Records";
    public static final String BY_TRIAL_VIEW = "By Trial";

    private TrialGroupUtil() {}

    public static class GroupedRecords {
        private final List<TrialGroup> groups;
        private final List<PerformanceRecord> ungrouped;

        public GroupedRecords(List<TrialGroup> groups, List<PerformanceRecord> ungrouped) {
            this.groups = groups;
            this.ungrouped = ungrouped;
        }

        public List<TrialGroup> getGroups() {
            return groups;
        }

        public List<PerformanceRecord> getUngrouped() {
            return ungrouped;
        }
    }

    public static GroupedRecords groupByTrial(List<PerformanceRecord> records) {
        Map<String, TrialGroupBuilder> builders = new LinkedHashMap<>();
        List<PerformanceRecord> ungrouped = new ArrayList<>();

        for (PerformanceRecord record : records) {
            String key = buildGroupKey(record);
            if (key == null) {
                ungrouped.add(record);
                continue;
            }

            builders.computeIfAbsent(key, TrialGroupBuilder::new).add(record);
        }

        List<TrialGroup> groups = new ArrayList<>();
        for (TrialGroupBuilder builder : builders.values()) {
            groups.add(builder.build());
        }

        groups.sort(Comparator.comparing(TrialGroupUtil::latestDateInGroup).reversed());
        ungrouped.sort(Comparator.comparing(PerformanceRecord::getDate).reversed());

        return new GroupedRecords(groups, ungrouped);
    }

    public static String buildGroupKey(PerformanceRecord record) {
        if (record == null) {
            return null;
        }

        String eventName = normalize(record.getEventName());
        if (eventName.isEmpty()) {
            return null;
        }

        return eventName + "|" + normalize(record.getLocation());
    }

    private static String latestDateInGroup(TrialGroup group) {
        return group.getRecords().stream()
                .map(PerformanceRecord::getDate)
                .max(String::compareTo)
                .orElse("");
    }

    private static String normalize(String value) {
        if (value == null) {
            return "";
        }
        return value.trim().toLowerCase(Locale.ROOT);
    }

    private static final class TrialGroupBuilder {
        private final String groupKey;
        private final String eventName;
        private final String location;
        private final List<PerformanceRecord> records = new ArrayList<>();

        private TrialGroupBuilder(String groupKey) {
            this.groupKey = groupKey;
            int separator = groupKey.indexOf('|');
            this.eventName = separator >= 0 ? groupKey.substring(0, separator) : groupKey;
            this.location = separator >= 0 ? groupKey.substring(separator + 1) : "";
        }

        private void add(PerformanceRecord record) {
            records.add(record);
            if (location.isEmpty() && !record.getLocation().isBlank()) {
                // Display name comes from the first record with readable text.
            }
        }

        private TrialGroup build() {
            String displayEvent = records.stream()
                    .map(PerformanceRecord::getEventName)
                    .filter(name -> name != null && !name.isBlank())
                    .findFirst()
                    .orElse("Trial");
            String displayLocation = records.stream()
                    .map(PerformanceRecord::getLocation)
                    .filter(loc -> loc != null && !loc.isBlank())
                    .findFirst()
                    .orElse("");
            return new TrialGroup(groupKey, displayEvent, displayLocation, records);
        }
    }
}
