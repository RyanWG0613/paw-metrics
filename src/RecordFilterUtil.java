import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.TreeSet;

/**
 * Shared filtering for history, dashboard stats, and graphs.
 */
public final class RecordFilterUtil {

    public static final String ALL_SPORTS_LABEL = "All Sports";
    public static final String ALL_SEASONS_LABEL = "All Seasons";
    public static final String ALL_SESSION_TYPES_LABEL = "All Types";
    public static final String ALL_DISCIPLINES_LABEL = "All Disciplines";
    public static final String ALL_DIVISIONS_LABEL = "All Divisions";

    private RecordFilterUtil() {}

    public static List<Integer> getAvailableYears(Dog dog) {
        TreeSet<Integer> years = new TreeSet<>(Collections.reverseOrder());

        for (PerformanceRecord record : dog.getListOfRecords()) {
            int year = extractYear(record.getDate());
            if (year > 0) {
                years.add(year);
            }
        }

        return new ArrayList<>(years);
    }

    /**
     * Returns the sport with the most logged records for this dog.
     * Ties prefer the earlier {@link SportType} enum value; with no records, defaults to Dock Diving.
     */
    public static SportType getSportWithMostRecords(Dog dog) {
        SportType bestSport = SportType.DOCK_DIVING;
        int bestCount = -1;

        if (dog == null) {
            return bestSport;
        }

        for (SportType sport : SportType.values()) {
            int count = 0;
            for (PerformanceRecord record : dog.getListOfRecords()) {
                if (record.getSportType() == sport) {
                    count++;
                }
            }
            if (count > bestCount) {
                bestCount = count;
                bestSport = sport;
            }
        }

        return bestSport;
    }

    public static int extractYear(String date) {
        if (date == null || date.isBlank()) {
            return -1;
        }

        String trimmed = date.trim();
        if (trimmed.length() >= 4 && trimmed.charAt(0) >= '0' && trimmed.charAt(0) <= '9') {
            try {
                if (trimmed.contains("-")) {
                    return Integer.parseInt(trimmed.substring(0, 4));
                }
                if (trimmed.length() == 4) {
                    return Integer.parseInt(trimmed);
                }
            } catch (NumberFormatException ignored) {
                return -1;
            }
        }

        return -1;
    }

    public static List<PerformanceRecord> filter(
            List<PerformanceRecord> records,
            SportType sport,
            Integer year,
            String searchText
    ) {
        return filter(records, sport, year, null, searchText);
    }

    public static List<PerformanceRecord> filter(
            List<PerformanceRecord> records,
            SportType sport,
            Integer year,
            RecordSessionType sessionType,
            String searchText
    ) {
        return filter(records, sport, year, sessionType, null, null, searchText);
    }

    public static List<PerformanceRecord> filter(
            List<PerformanceRecord> records,
            SportType sport,
            Integer year,
            RecordSessionType sessionType,
            DockDiscipline dockDiscipline,
            String searchText
    ) {
        return filter(records, sport, year, sessionType, dockDiscipline, null, searchText);
    }

    public static List<PerformanceRecord> filter(
            List<PerformanceRecord> records,
            SportType sport,
            Integer year,
            RecordSessionType sessionType,
            DockDiscipline dockDiscipline,
            DockDivision dockDivision,
            String searchText
    ) {
        String search = searchText == null ? "" : searchText.trim().toLowerCase();
        List<PerformanceRecord> filtered = new ArrayList<>();

        for (PerformanceRecord record : records) {
            if (sport != null && record.getSportType() != sport) {
                continue;
            }

            if (year != null && extractYear(record.getDate()) != year) {
                continue;
            }

            if (sessionType != null && record.getSessionType() != sessionType) {
                continue;
            }

            if (dockDiscipline != null) {
                if (record.getSportType() != SportType.DOCK_DIVING
                        || !DockStatsService.matchesDiscipline(record, dockDiscipline)) {
                    continue;
                }
            }

            if (dockDivision != null) {
                if (record.getSportType() != SportType.DOCK_DIVING
                        || !DockStatsService.matchesDivision(record, dockDivision)) {
                    continue;
                }
            }

            if (!search.isEmpty() && !matchesSearch(record, search)) {
                continue;
            }

            filtered.add(record);
        }

        return filtered;
    }

    public static List<PerformanceRecord> filterDogRecords(
            Dog dog,
            SportType sport,
            Integer year,
            String searchText
    ) {
        return filterDogRecords(dog, sport, year, null, null, searchText);
    }

    public static List<PerformanceRecord> filterDogRecords(
            Dog dog,
            SportType sport,
            Integer year,
            RecordSessionType sessionType,
            String searchText
    ) {
        return filterDogRecords(dog, sport, year, sessionType, null, searchText);
    }

    public static List<PerformanceRecord> filterDogRecords(
            Dog dog,
            SportType sport,
            Integer year,
            RecordSessionType sessionType,
            DockDiscipline dockDiscipline,
            String searchText
    ) {
        return filterDogRecords(dog, sport, year, sessionType, dockDiscipline, null, searchText);
    }

    public static List<PerformanceRecord> filterDogRecords(
            Dog dog,
            SportType sport,
            Integer year,
            RecordSessionType sessionType,
            DockDiscipline dockDiscipline,
            DockDivision dockDivision,
            String searchText
    ) {
        return filter(
                new ArrayList<>(dog.getListOfRecords()),
                sport,
                year,
                sessionType,
                dockDiscipline,
                dockDivision,
                searchText
        );
    }

    public static DockDiscipline parseDockDisciplineFilter(String selected) {
        if (selected == null || ALL_DISCIPLINES_LABEL.equals(selected)) {
            return null;
        }

        for (DockDiscipline discipline : DockDiscipline.selectableValues()) {
            if (discipline.getDisplayName().equals(selected)) {
                return discipline;
            }
        }

        return null;
    }

    public static DockDivision parseDockDivisionFilter(String selected) {
        if (selected == null || ALL_DIVISIONS_LABEL.equals(selected)) {
            return null;
        }

        for (DockDivision division : DockDivision.selectableValues()) {
            if (division.getDisplayName().equals(selected)) {
                return division;
            }
        }

        return null;
    }

    public static SportType parseSportFilter(String selected) {
        if (selected == null || ALL_SPORTS_LABEL.equals(selected)) {
            return null;
        }

        for (SportType sport : SportType.values()) {
            if (sport.getDisplayName().equals(selected)) {
                return sport;
            }
        }

        return null;
    }

    public static RecordSessionType parseSessionTypeFilter(String selected) {
        if (selected == null || ALL_SESSION_TYPES_LABEL.equals(selected)) {
            return null;
        }

        for (RecordSessionType sessionType : RecordSessionType.values()) {
            if (sessionType.getDisplayName().equals(selected)) {
                return sessionType;
            }
        }

        return null;
    }

    private static boolean matchesSearch(PerformanceRecord record, String search) {
        return contains(record.getEventName(), search)
                || contains(record.getLocation(), search)
                || contains(record.getNotes(), search)
                || contains(record.getDate(), search)
                || contains(record.getSportType().getDisplayName(), search)
                || contains(record.getSessionType().getDisplayName(), search)
                || contains(record.getHistoryDisciplineLabel(), search)
                || contains(record.getHistoryDivisionLabel(), search)
                || contains(record.getHistorySanctioningLabel(), search)
                || (record.isTitleLegEarned() && contains("title leg", search))
                || contains(record.getDisplayScore(), search);
    }

    private static boolean contains(String value, String search) {
        return value != null && !value.isBlank() && value.toLowerCase().contains(search);
    }
}
