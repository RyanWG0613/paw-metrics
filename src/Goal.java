import java.io.Serializable;
import java.util.UUID;

/**
 * A user-defined goal for a dog — score target or general milestone.
 */
public class Goal implements Serializable {

    private static final long serialVersionUID = 5829471039485729103L;

    private String id;
    private String description;
    private SportType sportType;
    private DockDiscipline dockDiscipline;
    private double targetScore;
    private boolean completed;

    public Goal(String description, SportType sportType, double targetScore) {
        this(null, description, sportType, null, targetScore, false);
    }

    public Goal(String description, SportType sportType, DockDiscipline dockDiscipline, double targetScore) {
        this(null, description, sportType, dockDiscipline, targetScore, false);
    }

    public Goal(String id, String description, SportType sportType, double targetScore, boolean completed) {
        this(id, description, sportType, null, targetScore, completed);
    }

    public Goal(
            String id,
            String description,
            SportType sportType,
            DockDiscipline dockDiscipline,
            double targetScore,
            boolean completed
    ) {
        this.id = (id == null || id.isBlank()) ? UUID.randomUUID().toString() : id;
        this.description = description != null ? description : "";
        this.sportType = sportType;
        this.dockDiscipline = sportType == SportType.DOCK_DIVING ? dockDiscipline : null;
        this.targetScore = targetScore;
        this.completed = completed;
    }

    public String getId() {
        return id;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public SportType getSportType() {
        return sportType;
    }

    public void setSportType(SportType sportType) {
        this.sportType = sportType;
        if (sportType != SportType.DOCK_DIVING) {
            this.dockDiscipline = null;
        }
    }

    public DockDiscipline getDockDiscipline() {
        return dockDiscipline;
    }

    public void setDockDiscipline(DockDiscipline dockDiscipline) {
        if (sportType == SportType.DOCK_DIVING) {
            this.dockDiscipline = dockDiscipline;
        }
    }

    public double getTargetScore() {
        return targetScore;
    }

    public void setTargetScore(double targetScore) {
        this.targetScore = targetScore;
    }

    public boolean isCompleted() {
        return completed;
    }

    public void setCompleted(boolean completed) {
        this.completed = completed;
    }

    public boolean isScoreGoal() {
        return sportType != null && targetScore > 0;
    }
}
