/**
 * Calculated progress toward a user goal.
 */
public class GoalProgress {

    private final double percent;
    private final String progressLabel;
    private final boolean completed;

    public GoalProgress(double percent, String progressLabel, boolean completed) {
        this.percent = Math.max(0, Math.min(100, percent));
        this.progressLabel = progressLabel;
        this.completed = completed;
    }

    public double getPercent() {
        return percent;
    }

    public String getProgressLabel() {
        return progressLabel;
    }

    public boolean isCompleted() {
        return completed;
    }
}
