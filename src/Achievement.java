/*
 * @author Ryan Gordon
 * @version 03/24/2026
 *   Represents one earned achievement badge for a dog.
 * */

import java.io.Serializable;

public class Achievement implements Serializable {

    private static final long serialVersionUID = 8943547585487518990L;

    private String achievementId;
    private String title;
    private String description;
    private String dateEarned;
    private SportType sportType;

    public Achievement(String achievementId, String title, String description, String dateEarned, SportType sportType) {
        this.achievementId = achievementId;
        this.title = title;
        this.description = description;
        this.dateEarned = dateEarned;
        this.sportType = sportType;
    }

    /** Legacy constructor for older save files. */
    public Achievement(String title, String description, String dateEarned, SportType sportType) {
        this(null, title, description, dateEarned, sportType);
    }

    public String getAchievementId() {
        return achievementId;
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

    public SportType getSportType() {
        return sportType;
    }

    public AchievementType getType() {
        AchievementType type = AchievementType.fromId(achievementId);
        if (type != null) {
            return type;
        }
        for (AchievementType candidate : AchievementType.values()) {
            if (candidate.getTitle().equals(title)) {
                return candidate;
            }
        }
        return null;
    }

    @Override
    public String toString() {
        return title + " - " + dateEarned;
    }
}
