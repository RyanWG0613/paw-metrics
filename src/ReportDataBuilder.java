import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Builds a report-ready snapshot from a Dog and export options.
 */
public class ReportDataBuilder {

    public DogReportData build(Dog dog, ReportConfig config) {
        DogReportData data = new DogReportData();

        data.setDogName(safe(dog.getDogName()));
        data.setBreed(safe(dog.getBreed()));
        data.setAge(dog.getAge());
        data.setSex(displayOrDash(dog.getSex()));
        data.setBirthday(displayOrDash(dog.getBirthday()));
        data.setHeight(displayOrDash(dog.getHeight()));
        data.setAbout(displayOrDash(dog.getAbout()));
        data.setPhotoImage(ReportImageLoader.loadDogPhoto(dog, 140));
        data.setGeneratedOn(LocalDate.now().format(DateTimeFormatter.ofPattern("MMMM d, yyyy")));

        Integer seasonYear = config.getSeasonYear();
        data.setScopeLabel(seasonYear == null ? "All Time" : seasonYear + " Season");

        SportType statsSport = config.getStatsSport();
        data.setStatsSportName(statsSport.getDisplayName());

        List<PerformanceRecord> scopedRecords = RecordFilterUtil.filterDogRecords(
                dog,
                null,
                seasonYear,
                null
        );

        StatsCalculator calculator = new StatsCalculator();
        PerformanceRecord best = calculator.getBestRecord(scopedRecords, statsSport);
        double average = calculator.getAverageScore(scopedRecords, statsSport);

        data.setPersonalBest(best == null ? "--" : formatScore(best.getScore()) + " " + best.getUnit());
        data.setAverageScore(average == 0 ? "--" : String.format("%.2f", average));
        data.setRecordCount(calculator.getTotalRecords(scopedRecords));
        data.setTitlesEarned(dog.getAchievementCount());

        data.setAchievements(buildAchievements(dog));
        data.setRecentRecords(buildRecentRecords(scopedRecords, config.getRecentRecordCount()));

        SportType graphSport = config.getGraphSport();
        data.setGraphCaption(buildGraphCaption(graphSport, seasonYear));
        data.setGraphImage(GraphImageRenderer.render(dog, graphSport, seasonYear, 520, 260));

        return data;
    }

    private List<DogReportData.AchievementRow> buildAchievements(Dog dog) {
        List<DogReportData.AchievementRow> rows = new ArrayList<>();

        for (Achievement achievement : dog.getListOfAchievements()) {
            AchievementType type = achievement.getType();
            String tierName = type != null ? type.getTier().name() : "BADGE";
            rows.add(new DogReportData.AchievementRow(
                    achievement.getTitle(),
                    achievement.getDescription(),
                    achievement.getDateEarned(),
                    tierName
            ));
        }

        return rows;
    }

    private List<DogReportData.RecordRow> buildRecentRecords(List<PerformanceRecord> records, int limit) {
        List<PerformanceRecord> sorted = new ArrayList<>(records);
        sorted.sort(Comparator.comparing(PerformanceRecord::getDate).reversed());

        List<DogReportData.RecordRow> rows = new ArrayList<>();
        int count = Math.min(limit, sorted.size());

        for (int i = 0; i < count; i++) {
            PerformanceRecord record = sorted.get(i);
            rows.add(new DogReportData.RecordRow(
                    safe(record.getDate()),
                    record.getSportType().getDisplayName(),
                    formatScore(record.getScore()) + " " + record.getUnit(),
                    displayOrDash(record.getEventName()),
                    displayOrDash(record.getLocation())
            ));
        }

        return rows;
    }

    private String buildGraphCaption(SportType graphSport, Integer seasonYear) {
        StringBuilder caption = new StringBuilder("Performance Over Time");

        if (graphSport != null) {
            caption.append(" — ").append(graphSport.getDisplayName());
        } else {
            caption.append(" — All Sports");
        }

        if (seasonYear != null) {
            caption.append(" (").append(seasonYear).append(" Season)");
        }

        return caption.toString();
    }

    private String safe(String value) {
        return value == null ? "" : value.trim();
    }

    private String displayOrDash(String value) {
        if (value == null || value.trim().isEmpty()) {
            return "—";
        }
        return value.trim();
    }

    private String formatScore(double score) {
        if (score == (long) score) {
            return String.valueOf((long) score);
        }
        return String.format("%.1f", score);
    }
}
