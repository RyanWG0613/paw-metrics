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

    private static final long serialVersionUID = -1727594326434034880L;

    private String date;
    private SportType sportType;
    private double score;
    private String eventName;
    private String location;
    private String notes;
    private RecordSessionType sessionType = RecordSessionType.COMPETITION;
    private DockDiscipline dockDiscipline;
    private DockDivision dockDivision;
    private SanctioningBody sanctioningBody;
    private String sanctioningBodyName;
    private boolean titleLegEarned;

    public PerformanceRecord(String date, SportType sportType, double score, String eventName, String notes) {
        this(date, sportType, score, eventName, "", notes, RecordSessionType.COMPETITION, null, null, "", false);
    }

    public PerformanceRecord(
            String date,
            SportType sportType,
            double score,
            String eventName,
            String location,
            String notes
    ) {
        this(date, sportType, score, eventName, location, notes, RecordSessionType.COMPETITION, null, null, "", false);
    }

    public PerformanceRecord(
            String date,
            SportType sportType,
            double score,
            String eventName,
            String location,
            String notes,
            RecordSessionType sessionType
    ) {
        this(date, sportType, score, eventName, location, notes, sessionType, null, null, "", false);
    }

    public PerformanceRecord(
            String date,
            SportType sportType,
            double score,
            String eventName,
            String location,
            String notes,
            RecordSessionType sessionType,
            DockDiscipline dockDiscipline
    ) {
        this(date, sportType, score, eventName, location, notes, sessionType, dockDiscipline, null, "", false);
    }

    public PerformanceRecord(
            String date,
            SportType sportType,
            double score,
            String eventName,
            String location,
            String notes,
            RecordSessionType sessionType,
            DockDiscipline dockDiscipline,
            DockDivision dockDivision,
            String sanctioningBodyName
    ) {
        this(date, sportType, score, eventName, location, notes, sessionType, dockDiscipline, dockDivision, sanctioningBodyName, false);
    }

    public PerformanceRecord(
            String date,
            SportType sportType,
            double score,
            String eventName,
            String location,
            String notes,
            RecordSessionType sessionType,
            DockDiscipline dockDiscipline,
            DockDivision dockDivision,
            SanctioningBody sanctioningBody
    ) {
        this(
                date,
                sportType,
                score,
                eventName,
                location,
                notes,
                sessionType,
                dockDiscipline,
                dockDivision,
                legacySanctioningToName(sanctioningBody),
                false
        );
        this.sanctioningBody = sanctioningBody;
    }

    public PerformanceRecord(
            String date,
            SportType sportType,
            double score,
            String eventName,
            String location,
            String notes,
            RecordSessionType sessionType,
            DockDiscipline dockDiscipline,
            DockDivision dockDivision,
            SanctioningBody sanctioningBody,
            boolean titleLegEarned
    ) {
        this(
                date,
                sportType,
                score,
                eventName,
                location,
                notes,
                sessionType,
                dockDiscipline,
                dockDivision,
                legacySanctioningToName(sanctioningBody),
                titleLegEarned
        );
        this.sanctioningBody = sanctioningBody;
    }

    public PerformanceRecord(
            String date,
            SportType sportType,
            double score,
            String eventName,
            String location,
            String notes,
            RecordSessionType sessionType,
            DockDiscipline dockDiscipline,
            DockDivision dockDivision,
            String sanctioningBodyName,
            boolean titleLegEarned
    ) {
        this.date = date;
        this.sportType = sportType;
        this.score = score;
        this.eventName = eventName;
        this.location = location != null ? location : "";
        this.notes = notes;
        this.sessionType = sessionType != null ? sessionType : RecordSessionType.COMPETITION;
        this.dockDiscipline = normalizeDockField(sportType, dockDiscipline);
        this.dockDivision = normalizeDockField(sportType, dockDivision);
        this.sanctioningBodyName = normalizeSanctioningName(sportType, sanctioningBodyName);
        this.sanctioningBody = null;
        this.titleLegEarned = sportType == SportType.DOCK_DIVING && titleLegEarned;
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
        if (sportType == SportType.DOCK_DIVING && dockDiscipline != null && dockDiscipline != DockDiscipline.UNSPECIFIED) {
            return dockDiscipline.getUnit();
        }
        return sportType.getUnit();
    }

    public String getEventName() {
        return eventName;
    }

    public String getLocation() {
        return location != null ? location : "";
    }

    public String getNotes() {
        return notes;
    }

    public RecordSessionType getSessionType() {
        return sessionType != null ? sessionType : RecordSessionType.COMPETITION;
    }

    public DockDiscipline getDockDiscipline() {
        return dockDiscipline;
    }

    public DockDivision getDockDivision() {
        return dockDivision;
    }

    public SanctioningBody getSanctioningBody() {
        return sanctioningBody;
    }

    public String getSanctioningBodyName() {
        if (sanctioningBodyName != null && !sanctioningBodyName.isBlank()) {
            return sanctioningBodyName.trim();
        }
        if (sanctioningBody != null
                && sanctioningBody != SanctioningBody.UNSPECIFIED
                && sanctioningBody != SanctioningBody.OTHER) {
            return sanctioningBody.getDisplayName();
        }
        return "";
    }

    public boolean isTitleLegEarned() {
        return titleLegEarned;
    }

    public void updateFromForm(
            String date,
            SportType sportType,
            double score,
            String eventName,
            String location,
            String notes,
            RecordSessionType sessionType,
            DockDiscipline dockDiscipline,
            DockDivision dockDivision,
            String sanctioningBodyName,
            boolean titleLegEarned
    ) {
        this.date = date;
        this.sportType = sportType;
        this.score = score;
        this.eventName = eventName;
        this.location = location != null ? location : "";
        this.notes = notes;
        this.sessionType = sessionType != null ? sessionType : RecordSessionType.COMPETITION;
        this.dockDiscipline = normalizeDockField(sportType, dockDiscipline);
        this.dockDivision = normalizeDockField(sportType, dockDivision);
        this.sanctioningBodyName = normalizeSanctioningName(sportType, sanctioningBodyName);
        this.sanctioningBody = null;
        this.titleLegEarned = sportType == SportType.DOCK_DIVING && titleLegEarned;
    }

    /** Used for stats, graphs, and personal bests. Legacy runs count as Distance Jump. */
    public DockDiscipline getEffectiveDockDiscipline() {
        if (sportType != SportType.DOCK_DIVING || dockDiscipline == null || dockDiscipline == DockDiscipline.UNSPECIFIED) {
            return DockDiscipline.DISTANCE;
        }
        return dockDiscipline;
    }

    /** Used in history cards so older runs stay honest about missing metadata. */
    public String getHistoryDisciplineLabel() {
        if (sportType != SportType.DOCK_DIVING) {
            return null;
        }
        if (dockDiscipline == null || dockDiscipline == DockDiscipline.UNSPECIFIED) {
            return DockDiscipline.UNSPECIFIED.getDisplayName();
        }
        return dockDiscipline.getDisplayName();
    }

    public String getHistoryDivisionLabel() {
        if (sportType != SportType.DOCK_DIVING) {
            return null;
        }
        if (dockDivision == null || dockDivision == DockDivision.UNSPECIFIED) {
            return DockDivision.UNSPECIFIED.getDisplayName();
        }
        return dockDivision.getDisplayName();
    }

    public String getHistorySanctioningLabel() {
        if (sportType != SportType.DOCK_DIVING) {
            return null;
        }

        String name = getSanctioningBodyName();
        if (name.isBlank()) {
            return SanctioningBodyNames.UNSPECIFIED_LABEL;
        }
        return name;
    }

    public String getDisplayScore() {
        if (sportType == SportType.DOCK_DIVING) {
            return DockScoreFormatter.formatRecordScore(this);
        }
        return score + " " + getUnit();
    }

    @Override
    public String toString() {
        if (sportType == SportType.DOCK_DIVING) {
            return date + " - " + sportType + " (" + getHistoryDisciplineLabel() + "): " + getDisplayScore();
        }
        return date + " - " + sportType + ": " + score + " " + getUnit();
    }

    private static <T> T normalizeDockField(SportType sportType, T value) {
        if (sportType != SportType.DOCK_DIVING || value == null) {
            return null;
        }
        return value;
    }

    private static String normalizeSanctioningName(SportType sportType, String value) {
        if (sportType != SportType.DOCK_DIVING) {
            return "";
        }
        return SanctioningBodyNames.normalize(value);
    }

    private static String legacySanctioningToName(SanctioningBody body) {
        if (body == null || body == SanctioningBody.UNSPECIFIED || body == SanctioningBody.OTHER) {
            return "";
        }
        return body.getDisplayName();
    }
}
