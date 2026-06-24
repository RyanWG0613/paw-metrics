/**
 * Applies title-leg updates when competition dock runs are saved.
 */
public final class NaddTitleService {

    private NaddTitleService() {}

    public static void applyTitleLegIfChecked(Dog dog, PerformanceRecord record) {
        if (dog == null || record == null || !record.isTitleLegEarned()) {
            return;
        }
        if (record.getSportType() != SportType.DOCK_DIVING) {
            return;
        }
        if (record.getSessionType() != RecordSessionType.COMPETITION) {
            return;
        }

        NaddTitleProgress target = findIncrementTarget(dog, record.getEffectiveDockDiscipline());
        if (target != null) {
            target.incrementLeg();
        }
    }

    public static int countTitleLegsFromRecords(Dog dog, NaddTitleProgress tracker) {
        if (dog == null || tracker == null) {
            return 0;
        }

        int count = 0;
        for (PerformanceRecord record : dog.getListOfRecords()) {
            if (!record.isTitleLegEarned()) {
                continue;
            }
            if (record.getSportType() != SportType.DOCK_DIVING) {
                continue;
            }
            if (record.getEffectiveDockDiscipline() != tracker.getDiscipline()) {
                continue;
            }
            count++;
        }
        return count;
    }

    public static void syncLegsFromRecords(Dog dog) {
        if (dog == null) {
            return;
        }

        for (NaddTitleProgress tracker : dog.getNaddTitleProgress()) {
            tracker.setLegsEarned(countTitleLegsFromRecords(dog, tracker));
        }
    }

    private static NaddTitleProgress findIncrementTarget(Dog dog, DockDiscipline discipline) {
        NaddTitleProgress singleMatch = null;

        for (NaddTitleProgress tracker : dog.getNaddTitleProgress()) {
            if (tracker.getDiscipline() != discipline || tracker.isComplete()) {
                continue;
            }
            if (singleMatch != null) {
                return firstIncomplete(dog, discipline);
            }
            singleMatch = tracker;
        }

        return singleMatch;
    }

    private static NaddTitleProgress firstIncomplete(Dog dog, DockDiscipline discipline) {
        for (NaddTitleProgress tracker : dog.getNaddTitleProgress()) {
            if (tracker.getDiscipline() == discipline && !tracker.isComplete()) {
                return tracker;
            }
        }
        return null;
    }
}
