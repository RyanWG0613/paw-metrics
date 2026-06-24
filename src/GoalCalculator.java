/**
 * Computes live progress for user-defined goals from a dog's records.
 */
public class GoalCalculator {

    public GoalProgress calculate(Dog dog, Goal goal) {
        if (goal.isCompleted()) {
            return new GoalProgress(100, "Completed", true);
        }

        if (!goal.isScoreGoal()) {
            return new GoalProgress(0, "Mark complete when done", false);
        }

        SportType sport = goal.getSportType();
        PerformanceRecord best = getBestRecord(dog, goal);
        double current = best == null ? 0 : best.getScore();
        double target = goal.getTargetScore();

        if (isHigherIsBetter(goal)) {
            boolean done = current >= target;
            double percent = target <= 0 ? 0 : (current / target) * 100;
            String label = formatGoalScore(current, goal) + " / " + formatGoalScore(target, goal);
            return new GoalProgress(done ? 100 : percent, label, done);
        }

        boolean done = best != null && current <= target;
        double percent;
        if (best == null || current <= 0) {
            percent = 0;
        } else if (current <= target) {
            percent = 100;
        } else {
            percent = Math.max(0, (target / current) * 100);
        }

        String label = best == null
                ? "No runs yet — target " + formatGoalScore(target, goal)
                : formatGoalScore(current, goal) + " / " + formatGoalScore(target, goal);

        return new GoalProgress(done ? 100 : percent, label, done);
    }

    public void syncCompletion(Dog dog, Goal goal) {
        if (!goal.isScoreGoal()) {
            return;
        }

        GoalProgress progress = calculate(dog, goal);
        goal.setCompleted(progress.isCompleted());
    }

    public void recalculateAll(Dog dog) {
        for (Goal goal : dog.getGoals()) {
            if (goal.isScoreGoal()) {
                syncCompletion(dog, goal);
            }
        }
    }

    private PerformanceRecord getBestRecord(Dog dog, Goal goal) {
        if (goal.getSportType() == SportType.DOCK_DIVING && goal.getDockDiscipline() != null) {
            return DockStatsService.getBestRecord(dog, goal.getDockDiscipline());
        }
        return dog.getBestRecord(goal.getSportType());
    }

    private boolean isHigherIsBetter(Goal goal) {
        if (goal.getSportType() == SportType.DOCK_DIVING && goal.getDockDiscipline() != null) {
            return goal.getDockDiscipline().isHigherIsBetter();
        }
        return goal.getSportType().isHigherIsBetter();
    }

    private String formatGoalScore(double score, Goal goal) {
        if (goal.getSportType() == SportType.DOCK_DIVING && goal.getDockDiscipline() != null) {
            if (goal.getDockDiscipline() == DockDiscipline.HYDRO_DASH) {
                return formatScore(score) + " sec";
            }
            return DockScoreFormatter.formatFeetInches(score);
        }
        return formatScore(score) + " " + goal.getSportType().getUnit();
    }

    private String formatScore(double score) {
        if (score == (long) score) {
            return String.valueOf((long) score);
        }
        return String.format("%.1f", score);
    }
}
