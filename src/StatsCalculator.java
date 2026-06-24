/*
 * @author Ryan Gordon
 * @version 03/28/2026
 *   This class should:
 *      Hold Total Records, Best Score (per sport), Most recent Record, and Average Score
 * */

import java.util.List;

public class StatsCalculator {

    public int getTotalRecords(Dog dog) {
        return dog.getListOfRecords().size();
    }

    public int getTotalRecords(List<PerformanceRecord> records) {
        return records.size();
    }

    public double getBestScore(Dog dog, SportType sportType) {
        double best = 0;

        for (PerformanceRecord record : dog.getListOfRecords()) {
            if (record.getSportType() == sportType) {
                if (record.getScore() > best) {
                    best = record.getScore();
                }
            }
        }

        return best;
    }

    public PerformanceRecord getMostRecentRecord(Dog dog, SportType sportType) {
        PerformanceRecord mostRecent = null;

        for (PerformanceRecord record : dog.getListOfRecords()) {
            if (record.getSportType() == sportType) {
                if (mostRecent == null ||
                        record.getDate().compareTo(mostRecent.getDate()) > 0) {
                    mostRecent = record;
                }
            }
        }

        return mostRecent;
    }

    public double getAverageScore(Dog dog, SportType sportType) {
        double total = 0;
        int count = 0;

        for (PerformanceRecord record : dog.getListOfRecords()) {
            if (record.getSportType() == sportType) {
                total += record.getScore();
                count++;
            }
        }

        if (count == 0) return 0;

        return total / count;
    }

    public PerformanceRecord getBestRecord(Dog dog, SportType sportType) {
        PerformanceRecord bestRecord = null;

        for (PerformanceRecord record : dog.getListOfRecords()) {
            if (record.getSportType() == sportType) {
                if (bestRecord == null || record.getScore() > bestRecord.getScore()) {
                    bestRecord = record;
                }
            }
        }

        return bestRecord;
    }

    public PerformanceRecord getBestRecord(List<PerformanceRecord> records, SportType sportType) {
        PerformanceRecord bestRecord = null;

        for (PerformanceRecord record : records) {
            if (record.getSportType() == sportType) {
                if (bestRecord == null || isBetterScore(sportType, record, bestRecord)) {
                    bestRecord = record;
                }
            }
        }

        return bestRecord;
    }

    public double getAverageScore(List<PerformanceRecord> records, SportType sportType) {
        double total = 0;
        int count = 0;

        for (PerformanceRecord record : records) {
            if (record.getSportType() == sportType) {
                total += record.getScore();
                count++;
            }
        }

        if (count == 0) {
            return 0;
        }

        return total / count;
    }

    private boolean isBetterScore(SportType sportType, PerformanceRecord candidate, PerformanceRecord currentBest) {
        if (sportType.isHigherIsBetter()) {
            return candidate.getScore() > currentBest.getScore();
        }
        return candidate.getScore() < currentBest.getScore();
    }
}
