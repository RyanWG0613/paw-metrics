import java.io.File;

/**
 * Options for generating a printable dog performance report.
 */
public class ReportConfig {

    private File outputFile;
    private SportType statsSport = SportType.DOCK_DIVING;
    private SportType graphSport;
    private Integer seasonYear;
    private int recentRecordCount = 5;

    public File getOutputFile() {
        return outputFile;
    }

    public void setOutputFile(File outputFile) {
        this.outputFile = outputFile;
    }

    public SportType getStatsSport() {
        return statsSport;
    }

    public void setStatsSport(SportType statsSport) {
        this.statsSport = statsSport != null ? statsSport : SportType.DOCK_DIVING;
    }

    public SportType getGraphSport() {
        return graphSport;
    }

    public void setGraphSport(SportType graphSport) {
        this.graphSport = graphSport;
    }

    public Integer getSeasonYear() {
        return seasonYear;
    }

    public void setSeasonYear(Integer seasonYear) {
        this.seasonYear = seasonYear;
    }

    public int getRecentRecordCount() {
        return recentRecordCount;
    }

    public void setRecentRecordCount(int recentRecordCount) {
        this.recentRecordCount = Math.max(1, recentRecordCount);
    }
}
