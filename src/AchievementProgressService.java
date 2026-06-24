import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Finds the closest locked achievements for dashboard motivation.
 */
public class AchievementProgressService {

    private final AchievementEngine engine = new AchievementEngine();

    public List<AchievementProgress> getIncompleteProgress(Dog dog) {
        List<AchievementProgress> progressList = new ArrayList<>();

        for (AchievementRule rule : AchievementCatalog.getRules()) {
            if (engine.hasAchievement(dog, rule.getType())) {
                continue;
            }

            AchievementProgress progress = rule.getProgress(dog);
            if (progress != null) {
                progressList.add(progress);
            }
        }

        progressList.sort(Comparator.comparingDouble(AchievementProgress::getPercent).reversed());
        return progressList;
    }

    public AchievementProgress getNextAchievement(Dog dog) {
        List<AchievementProgress> progressList = getIncompleteProgress(dog);
        return progressList.isEmpty() ? null : progressList.get(0);
    }

    public List<AchievementDisplayItem> getProfileAchievementsSorted(Dog dog) {
        List<AchievementDisplayItem> earnedItems = buildEarnedItemsInUnlockOrder(dog);
        List<AchievementDisplayItem> lockedItems = buildLockedItems(dog, earnedTypesFrom(earnedItems));
        sortLockedByProgress(lockedItems);

        List<AchievementDisplayItem> items = new ArrayList<>(earnedItems);
        items.addAll(lockedItems);
        return items;
    }

    public List<AchievementDisplayItem> getProfileAchievementsSorted(Dog dog, SportType sportFilter) {
        List<AchievementDisplayItem> items = getProfileAchievementsSorted(dog);
        if (sportFilter == null) {
            return items;
        }

        List<AchievementDisplayItem> filtered = new ArrayList<>();
        for (AchievementDisplayItem item : items) {
            if (sportFilter.equals(item.getType().getSportType())) {
                filtered.add(item);
            }
        }
        return filtered;
    }

    private List<AchievementDisplayItem> buildEarnedItemsInUnlockOrder(Dog dog) {
        List<AchievementDisplayItem> earnedItems = new ArrayList<>();
        Set<AchievementType> seenTypes = new HashSet<>();

        for (Achievement earned : dog.getListOfAchievements()) {
            AchievementType type = earned.getType();
            if (type == null || seenTypes.contains(type)) {
                continue;
            }

            seenTypes.add(type);
            earnedItems.add(new AchievementDisplayItem(type, true, earned, null, 100));
        }

        return earnedItems;
    }

    private Set<AchievementType> earnedTypesFrom(List<AchievementDisplayItem> earnedItems) {
        Set<AchievementType> earnedTypes = new HashSet<>();
        for (AchievementDisplayItem item : earnedItems) {
            earnedTypes.add(item.getType());
        }
        return earnedTypes;
    }

    private List<AchievementDisplayItem> buildLockedItems(Dog dog, Set<AchievementType> earnedTypes) {
        List<AchievementDisplayItem> lockedItems = new ArrayList<>();

        for (AchievementType type : AchievementCatalog.getAllTypes()) {
            if (earnedTypes.contains(type)) {
                continue;
            }

            AchievementRule rule = findRule(type);
            AchievementProgress progress = rule != null ? rule.getProgress(dog) : null;
            double percent = progress != null ? progress.getPercent() : 0;
            lockedItems.add(new AchievementDisplayItem(type, false, null, progress, percent));
        }

        return lockedItems;
    }

    private void sortLockedByProgress(List<AchievementDisplayItem> lockedItems) {
        lockedItems.sort(Comparator
                .comparingDouble(AchievementDisplayItem::getSortPercent).reversed()
                .thenComparing(item -> item.getType().getTitle()));
    }

    private Achievement findEarnedAchievement(Dog dog, AchievementType type) {
        if (engine.hasAchievement(dog, type)) {
            for (Achievement earned : dog.getListOfAchievements()) {
                if (earned.getType() == type) {
                    return earned;
                }
                if (type.getId().equals(earned.getAchievementId())) {
                    return earned;
                }
                if ((earned.getAchievementId() == null || earned.getAchievementId().isBlank())
                        && type.getTitle().equals(earned.getTitle())) {
                    return earned;
                }
            }
        }
        return null;
    }

    private AchievementRule findRule(AchievementType type) {
        for (AchievementRule rule : AchievementCatalog.getRules()) {
            if (rule.getType() == type) {
                return rule;
            }
        }
        return null;
    }
}
