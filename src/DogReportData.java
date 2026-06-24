import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;

/**
 * Snapshot of all data needed to render a PDF report.
 */
public class DogReportData {

    public static class AchievementRow {
        private final String title;
        private final String description;
        private final String dateEarned;
        private final String tierName;

        public AchievementRow(String title, String description, String dateEarned, String tierName) {
            this.title = title;
            this.description = description;
            this.dateEarned = dateEarned;
            this.tierName = tierName;
        }

        public String getTitle() {
            return title;
        }

        public String getDescription() {
            return description;
        }

        public String getDateEarned() {
            return dateEarned;
        }

        public String getTierName() {
            return tierName;
        }
    }

    public static class RecordRow {
        private final String date;
        private final String sport;
        private final String score;
        private final String event;
        private final String location;

        public RecordRow(String date, String sport, String score, String event, String location) {
            this.date = date;
            this.sport = sport;
            this.score = score;
            this.event = event;
            this.location = location;
        }

        public String getDate() {
            return date;
        }

        public String getSport() {
            return sport;
        }

        public String getScore() {
            return score;
        }

        public String getEvent() {
            return event;
        }

        public String getLocation() {
            return location;
        }
    }

    private String dogName;
    private String breed;
    private int age;
    private String sex;
    private String birthday;
    private String height;
    private String about;

    private BufferedImage photoImage;

    private String scopeLabel;
    private String statsSportName;
    private String personalBest;
    private String averageScore;
    private int recordCount;
    private int titlesEarned;

    private List<AchievementRow> achievements = new ArrayList<>();
    private List<RecordRow> recentRecords = new ArrayList<>();

    private BufferedImage graphImage;
    private String graphCaption;
    private String generatedOn;

    public String getDogName() {
        return dogName;
    }

    public void setDogName(String dogName) {
        this.dogName = dogName;
    }

    public String getBreed() {
        return breed;
    }

    public void setBreed(String breed) {
        this.breed = breed;
    }

    public int getAge() {
        return age;
    }

    public void setAge(int age) {
        this.age = age;
    }

    public String getSex() {
        return sex;
    }

    public void setSex(String sex) {
        this.sex = sex;
    }

    public String getBirthday() {
        return birthday;
    }

    public void setBirthday(String birthday) {
        this.birthday = birthday;
    }

    public String getHeight() {
        return height;
    }

    public void setHeight(String height) {
        this.height = height;
    }

    public String getAbout() {
        return about;
    }

    public void setAbout(String about) {
        this.about = about;
    }

    public BufferedImage getPhotoImage() {
        return photoImage;
    }

    public void setPhotoImage(BufferedImage photoImage) {
        this.photoImage = photoImage;
    }

    public String getScopeLabel() {
        return scopeLabel;
    }

    public void setScopeLabel(String scopeLabel) {
        this.scopeLabel = scopeLabel;
    }

    public String getStatsSportName() {
        return statsSportName;
    }

    public void setStatsSportName(String statsSportName) {
        this.statsSportName = statsSportName;
    }

    public String getPersonalBest() {
        return personalBest;
    }

    public void setPersonalBest(String personalBest) {
        this.personalBest = personalBest;
    }

    public String getAverageScore() {
        return averageScore;
    }

    public void setAverageScore(String averageScore) {
        this.averageScore = averageScore;
    }

    public int getRecordCount() {
        return recordCount;
    }

    public void setRecordCount(int recordCount) {
        this.recordCount = recordCount;
    }

    public int getTitlesEarned() {
        return titlesEarned;
    }

    public void setTitlesEarned(int titlesEarned) {
        this.titlesEarned = titlesEarned;
    }

    public List<AchievementRow> getAchievements() {
        return achievements;
    }

    public void setAchievements(List<AchievementRow> achievements) {
        this.achievements = achievements;
    }

    public List<RecordRow> getRecentRecords() {
        return recentRecords;
    }

    public void setRecentRecords(List<RecordRow> recentRecords) {
        this.recentRecords = recentRecords;
    }

    public BufferedImage getGraphImage() {
        return graphImage;
    }

    public void setGraphImage(BufferedImage graphImage) {
        this.graphImage = graphImage;
    }

    public String getGraphCaption() {
        return graphCaption;
    }

    public void setGraphCaption(String graphCaption) {
        this.graphCaption = graphCaption;
    }

    public String getGeneratedOn() {
        return generatedOn;
    }

    public void setGeneratedOn(String generatedOn) {
        this.generatedOn = generatedOn;
    }
}
