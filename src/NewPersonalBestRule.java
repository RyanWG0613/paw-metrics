import java.util.ArrayList;
import java.util.Comparator;

public class NewPersonalBestRule implements AchievementRule {

    @Override
    public AchievementType getType() {
        return AchievementType.NEW_PERSONAL_BEST;
    }

    @Override
    public boolean isUnlocked(Dog dog) {
        for (SportType sport : SportType.values()) {
            if (hadPersonalBestMoment(dog, sport)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean isUnlockedAfterRecord(Dog dog, PerformanceRecord record) {
        return isNewPersonalBest(dog, record);
    }

    private boolean isNewPersonalBest(Dog dog, PerformanceRecord newRecord) {
        SportType sport = newRecord.getSportType();
        ArrayList<PerformanceRecord> sportRecords = dog.getRecordsBySport(sport);

        if (sportRecords.size() <= 1) {
            return false;
        }

        PerformanceRecord previousBest = null;
        for (PerformanceRecord record : sportRecords) {
            if (record == newRecord || !isSameComparisonGroup(record, newRecord)) {
                continue;
            }
            if (previousBest == null || isBetterScore(sport, record, previousBest)) {
                previousBest = record;
            }
        }

        if (previousBest == null) {
            return true;
        }

        return isBetterScore(sport, newRecord, previousBest);
    }

    private boolean hadPersonalBestMoment(Dog dog, SportType sport) {
        ArrayList<PerformanceRecord> records = new ArrayList<>(dog.getRecordsBySport(sport));
        if (records.size() < 2) {
            return false;
        }

        records.sort(Comparator.comparing(PerformanceRecord::getDate));

        PerformanceRecord bestSoFar = records.get(0);
        for (int i = 1; i < records.size(); i++) {
            PerformanceRecord record = records.get(i);
            if (!isSameComparisonGroup(record, bestSoFar)) {
                continue;
            }
            if (isBetterScore(sport, record, bestSoFar)) {
                return true;
            }
            if (!isBetterScore(sport, bestSoFar, record)) {
                bestSoFar = record;
            }
        }
        return false;
    }

    private boolean isSameComparisonGroup(PerformanceRecord left, PerformanceRecord right) {
        if (left.getSportType() != right.getSportType()) {
            return false;
        }
        if (left.getSportType() == SportType.DOCK_DIVING) {
            return left.getEffectiveDockDiscipline() == right.getEffectiveDockDiscipline();
        }
        return true;
    }

    private boolean isBetterScore(SportType sport, PerformanceRecord candidate, PerformanceRecord currentBest) {
        if (sport == SportType.DOCK_DIVING) {
            DockDiscipline discipline = candidate.getEffectiveDockDiscipline();
            if (discipline.isHigherIsBetter()) {
                return candidate.getScore() > currentBest.getScore();
            }
            return candidate.getScore() < currentBest.getScore();
        }
        if (sport.isHigherIsBetter()) {
            return candidate.getScore() > currentBest.getScore();
        }
        return candidate.getScore() < currentBest.getScore();
    }
}
