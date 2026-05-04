/*
 * @author Ryan Gordon
 * @version 03/23/2026
 *   This class should:
 *      Represent one logged event or run
 *      Store the score, date, sport type, and notes
 *      Provide record details when displayed in history
 * */

import java.io.Serializable;

public class PerformanceRecord implements Serializable {

    // Fields
    private String date;
    private SportType sportType;
    private double score;
    private String eventName;
    private String notes;

    public PerformanceRecord(String date, SportType sportType, double score, String eventName, String notes) {

        this.date = date;
        this.sportType = sportType;
        this.score = score;
        this.eventName = eventName;
        this.notes = notes;
    }

    public String getDate() {
        return date;
    }

    public SportType getSportType() {
        return sportType;
    }

    public double getScore() {
        return score;
    }

    public String getUnit() {
        return sportType.getUnit();
    }

    public String getEventName() {
        return eventName;
    }

    public String getNotes() {
        return notes;
    }

    public String getDisplayScore() {
        return score + " " + sportType.getUnit();
    }

    @Override
    public String toString() {
        return date + " - " + sportType + ": " + score + " " + sportType.getUnit();
    }
}
