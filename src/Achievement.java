/*
 * @author Ryan Gordon
 * @version 03/24/2026
 *   This class should:
 *      Represent one logged event or run
 *      Store the score, date, sport type, and notes
 *      Provide record details when displayed in history
 * */

import java.io.Serializable;

public class Achievement implements Serializable {

    // Fields
    private String title;
    private String description;
    private String dateEarned;
    private SportType sportType;

    // Custom Constructor
    public Achievement(String title, String description, String dateEarned, SportType sportType) {
        this.title = title;
        this.description = description;
        this.dateEarned = dateEarned;
        this.sportType = sportType;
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

    @Override
    public String toString() {
        return title + " (" + sportType + ") - " + dateEarned;
    }
}
