import java.io.Serializable;
import java.util.UUID;

/**
 * Tracks progress toward an NADD title for one dock discipline.
 */
public class NaddTitleProgress implements Serializable {

    private static final long serialVersionUID = 3948571203847561L;

    private String id;
    private DockDiscipline discipline;
    private String titleName;
    private int legsEarned;
    private int legsRequired;
    private String notes;

    public NaddTitleProgress(DockDiscipline discipline, String titleName, int legsRequired) {
        this(null, discipline, titleName, 0, legsRequired, "");
    }

    public NaddTitleProgress(
            String id,
            DockDiscipline discipline,
            String titleName,
            int legsEarned,
            int legsRequired,
            String notes
    ) {
        this.id = (id == null || id.isBlank()) ? UUID.randomUUID().toString() : id;
        this.discipline = discipline != null ? discipline : DockDiscipline.DISTANCE;
        this.titleName = titleName != null ? titleName.trim() : "";
        this.legsEarned = Math.max(0, legsEarned);
        this.legsRequired = Math.max(1, legsRequired);
        this.notes = notes != null ? notes : "";
    }

    public String getId() {
        return id;
    }

    public DockDiscipline getDiscipline() {
        return discipline;
    }

    public String getTitleName() {
        return titleName;
    }

    public void setTitleName(String titleName) {
        this.titleName = titleName != null ? titleName.trim() : "";
    }

    public void setDiscipline(DockDiscipline discipline) {
        this.discipline = discipline != null ? discipline : DockDiscipline.DISTANCE;
    }

    public int getLegsEarned() {
        return legsEarned;
    }

    public void setLegsEarned(int legsEarned) {
        this.legsEarned = Math.max(0, legsEarned);
    }

    public int getLegsRequired() {
        return legsRequired;
    }

    public void setLegsRequired(int legsRequired) {
        this.legsRequired = Math.max(1, legsRequired);
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes != null ? notes : "";
    }

    public boolean isComplete() {
        return legsEarned >= legsRequired;
    }

    public String getProgressLabel() {
        return legsEarned + " / " + legsRequired + " legs";
    }

    public void incrementLeg() {
        if (!isComplete()) {
            legsEarned++;
        }
    }

    public void decrementLeg() {
        if (legsEarned > 0) {
            legsEarned--;
        }
    }
}
