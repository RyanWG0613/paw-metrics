import java.util.ArrayList;
import java.util.List;

/**
 * Saves a performance record and runs goal/achievement updates.
 */
public class RecordSaveService {

    public static final class SaveResult {
        private final boolean personalBest;
        private final List<Achievement> newUnlocks;

        public SaveResult(boolean personalBest, List<Achievement> newUnlocks) {
            this.personalBest = personalBest;
            this.newUnlocks = newUnlocks;
        }

        public boolean isPersonalBest() {
            return personalBest;
        }

        public List<Achievement> getNewUnlocks() {
            return newUnlocks;
        }
    }

    public SaveResult saveRecord(Dog dog, PerformanceRecord record, ArrayList<Dog> allDogs) {
        dog.addRecord(record);

        GoalCalculator goalCalculator = new GoalCalculator();
        for (Goal goal : dog.getGoals()) {
            goalCalculator.syncCompletion(dog, goal);
        }

        AchievementEngine achievementEngine = new AchievementEngine();
        List<Achievement> newUnlocks = achievementEngine.evaluateAfterRecordAdded(dog, record);
        boolean personalBest = new NewPersonalBestRule().isUnlockedAfterRecord(dog, record);
        NaddTitleService.applyTitleLegIfChecked(dog, record);

        new DataManager().saveDogs(allDogs);
        return new SaveResult(personalBest, newUnlocks);
    }

    public void updateRecord(
            Dog dog,
            PerformanceRecord record,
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
            boolean titleLegEarned,
            ArrayList<Dog> allDogs
    ) {
        record.updateFromForm(
                date,
                sportType,
                score,
                eventName,
                location,
                notes,
                sessionType,
                dockDiscipline,
                dockDivision,
                sanctioningBodyName,
                titleLegEarned
        );

        new GoalCalculator().recalculateAll(dog);
        new AchievementEngine().recalculateAchievements(dog);
        NaddTitleService.syncLegsFromRecords(dog);
        new DataManager().saveDogs(allDogs);
    }
}
