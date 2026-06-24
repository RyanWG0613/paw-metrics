/**
 * Builds dashboard summary values for the compact identity summary bar.
 */
public final class AtAGlanceService {

    private AtAGlanceService() {}

    public static SummaryData buildSummary(Dog dog) {
        String primarySport = resolvePrimarySport(dog);
        String currentTitle = resolveCurrentTitle(dog);
        String lastRecord = resolveLastRecord(dog);
        return new SummaryData(primarySport, currentTitle, lastRecord);
    }

    private static String resolvePrimarySport(Dog dog) {
        if (dog.getRecordCount() <= 0) {
            return "No records yet";
        }
        return RecordFilterUtil.getSportWithMostRecords(dog).getDisplayName();
    }

    private static String resolveCurrentTitle(Dog dog) {
        TitleHighlightHelper.FeaturedTitle title = TitleHighlightHelper.getFeaturedTitle(dog);
        if (title != null && title.getTitleName() != null && !title.getTitleName().isBlank()) {
            return title.getTitleName();
        }
        return "No title yet";
    }

    private static String resolveLastRecord(Dog dog) {
        PerformanceRecord latest = findLatestRecord(dog);
        if (latest == null) {
            return "No records yet";
        }
        return formatRecordDate(latest.getDate());
    }

    private static PerformanceRecord findLatestRecord(Dog dog) {
        PerformanceRecord latest = null;
        for (PerformanceRecord record : dog.getListOfRecords()) {
            if (latest == null || record.getDate().compareTo(latest.getDate()) > 0) {
                latest = record;
            }
        }
        return latest;
    }

    private static String formatRecordDate(String date) {
        if (date == null || date.isBlank()) {
            return "Recent";
        }
        String trimmed = date.trim();
        if (trimmed.length() >= 10 && trimmed.charAt(4) == '-') {
            return trimmed.substring(5, 7) + "/"
                    + trimmed.substring(8, 10) + "/"
                    + trimmed.substring(0, 4);
        }
        return trimmed;
    }

    public static final class SummaryData {
        private final String primarySport;
        private final String currentTitle;
        private final String lastRecord;

        public SummaryData(String primarySport, String currentTitle, String lastRecord) {
            this.primarySport = primarySport;
            this.currentTitle = currentTitle;
            this.lastRecord = lastRecord;
        }

        public String getPrimarySport() {
            return primarySport;
        }

        public String getCurrentTitle() {
            return currentTitle;
        }

        public String getLastRecord() {
            return lastRecord;
        }

        public boolean isPrimarySportPlaceholder() {
            return "No records yet".equals(primarySport);
        }

        public boolean isCurrentTitlePlaceholder() {
            return "No title yet".equals(currentTitle);
        }

        public boolean isLastRecordPlaceholder() {
            return "No records yet".equals(lastRecord);
        }
    }
}
