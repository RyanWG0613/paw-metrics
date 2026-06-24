import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Builds chronological milestone events for the lifetime timeline.
 */
public final class LifetimeTimelineService {

    private LifetimeTimelineService() {}

    public static List<TimelineEvent> buildEvents(Dog dog) {
        List<TimelineEvent> events = new ArrayList<>();

        PerformanceRecord firstRecord = findFirstRecord(dog);
        if (firstRecord != null) {
            events.add(new TimelineEvent(
                    firstRecord.getDate(),
                    "First performance logged",
                    firstRecord.getSportType().getDisplayName() + " • " + firstRecord.getDisplayScore()
            ));
        }

        Achievement earliestAchievement = findEarliestAchievement(dog);
        if (earliestAchievement != null) {
            events.add(new TimelineEvent(
                    earliestAchievement.getDateEarned(),
                    "First badge earned",
                    earliestAchievement.getTitle()
            ));
        }

        for (NaddTitleProgress tracker : dog.getNaddTitleProgress()) {
            if (tracker.isComplete()) {
                events.add(new TimelineEvent(
                        "",
                        "Title earned",
                        tracker.getTitleName() + " • " + tracker.getDiscipline().getDisplayName()
                ));
            }
        }

        PerformanceRecord bestDock = DockStatsService.getBestRecord(dog, DockDiscipline.DISTANCE);
        if (bestDock != null) {
            events.add(new TimelineEvent(
                    bestDock.getDate(),
                    "Personal best",
                    "Distance Jump • " + DockScoreFormatter.formatRecordScore(bestDock)
            ));
        }

        events.sort(Comparator.comparing(TimelineEvent::sortKey));
        if (events.size() > 6) {
            return new ArrayList<>(events.subList(0, 6));
        }
        return events;
    }

    private static PerformanceRecord findFirstRecord(Dog dog) {
        PerformanceRecord first = null;
        for (PerformanceRecord record : dog.getListOfRecords()) {
            if (first == null || record.getDate().compareTo(first.getDate()) < 0) {
                first = record;
            }
        }
        return first;
    }

    private static Achievement findEarliestAchievement(Dog dog) {
        Achievement earliest = null;
        for (Achievement achievement : dog.getListOfAchievements()) {
            if (earliest == null || achievement.getDateEarned().compareTo(earliest.getDateEarned()) < 0) {
                earliest = achievement;
            }
        }
        return earliest;
    }

    public static final class TimelineEvent {
        private final String date;
        private final String title;
        private final String detail;

        public TimelineEvent(String date, String title, String detail) {
            this.date = date != null ? date : "";
            this.title = title;
            this.detail = detail;
        }

        public String getDate() {
            return date;
        }

        public String getTitle() {
            return title;
        }

        public String getDetail() {
            return detail;
        }

        private String sortKey() {
            return date.isBlank() ? "9999-99-99" : date;
        }

        public String getDisplayDate() {
            if (date.isBlank()) {
                return "Milestone";
            }
            if (date.length() >= 10 && date.contains("-")) {
                return date.substring(0, 10);
            }
            return date;
        }
    }
}
