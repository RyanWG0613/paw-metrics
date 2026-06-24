/*
* @author Ryan Gordon
* @version 03/23/2026
*   This class should:
*       Store a dog's profile data
*       Store the dog's sport records
*       Return summary info about the dog
*       Add a new performance entry
* */

import java.sql.Array;
import java.util.ArrayList;
import java.io.Serializable;

public class Dog implements Serializable {

    private static final long serialVersionUID = 8405168898361691435L;

    // Fields
    private String dogName;
    private String breed;
    private int age;
    private String photoPath;

    private String sex;
    private String birthday;
    private String height;
    private String about;
    private String registeredName;
    private String teamName;

    private ArrayList<PerformanceRecord> listOfRecords;
    private ArrayList<Achievement> listOfAchievements;

    private ArrayList<String> extraPhotoPaths;
    private ArrayList<Goal> listOfGoals;
    private ArrayList<String> favoriteAchievementIds;
    private DockDivision currentNaddDivision;
    private ArrayList<NaddTitleProgress> naddTitleProgress;
    private ArrayList<String> sanctioningBodyOptions;
    private DogStatus status = DogStatus.ACTIVE;

    // Custom constructor
    public Dog(String dogName, String breed, int age, String photoPath,
               String sex, String birthday, String height, String about) {

        this.dogName = dogName;
        this.breed = breed;
        this.age = age;
        this.photoPath = photoPath;

        this.sex = sex;
        this.birthday = birthday;
        this.height = height;
        this.about = about;

        this.listOfRecords = new ArrayList<>();
        this.listOfAchievements = new ArrayList<>();

        this.extraPhotoPaths = new ArrayList<>();
        this.listOfGoals = new ArrayList<>();
        this.favoriteAchievementIds = new ArrayList<>();
        this.naddTitleProgress = new ArrayList<>();
        this.sanctioningBodyOptions = new ArrayList<>();
        this.status = DogStatus.ACTIVE;
    }

    public String getSex() {
        return sex;
    }

    public String getBirthday() {
        return birthday;
    }

    public String getHeight() {
        return height;
    }

    public String getAbout() {
        return about;
    }

    public String getRegisteredName() {
        return registeredName;
    }

    /** Registered name wrapped in quotation marks for display. */
    public String getRegisteredNameDisplay() {
        if (registeredName == null || registeredName.trim().isEmpty()) {
            return null;
        }
        String trimmed = registeredName.trim();
        if (trimmed.length() >= 2 && trimmed.startsWith("\"") && trimmed.endsWith("\"")) {
            trimmed = trimmed.substring(1, trimmed.length() - 1).trim();
        }
        if (trimmed.isEmpty()) {
            return null;
        }
        return "\"" + trimmed + "\"";
    }

    public String getTeamName() {
        return teamName;
    }

    public void setDogName(String dogName) {
        this.dogName = dogName;
    }

    public void setBreed(String breed) {
        this.breed = breed;
    }

    public void setAge(int age) {
        this.age = age;
    }

    public void setPhotoPath(String photoPath) {
        this.photoPath = photoPath;
    }

    public void setSex(String sex) {
        this.sex = sex;
    }

    public void setBirthday(String birthday) {
        this.birthday = birthday;
    }

    public void setHeight(String height) {
        this.height = height;
    }

    public void setAbout(String about) {
        this.about = about;
    }

    public void setRegisteredName(String registeredName) {
        this.registeredName = registeredName;
    }

    public void setTeamName(String teamName) {
        this.teamName = teamName;
    }

    public DogStatus getStatus() {
        return status != null ? status : DogStatus.ACTIVE;
    }

    public void setStatus(DogStatus status) {
        this.status = status != null ? status : DogStatus.ACTIVE;
    }

    public DockDivision getCurrentNaddDivision() {
        return currentNaddDivision;
    }

    public void setCurrentNaddDivision(DockDivision currentNaddDivision) {
        this.currentNaddDivision = currentNaddDivision;
    }

    public String getCurrentNaddDivisionLabel() {
        if (currentNaddDivision == null || currentNaddDivision == DockDivision.UNSPECIFIED) {
            return DockDivision.UNSPECIFIED.getDisplayName();
        }
        return currentNaddDivision.getDisplayName();
    }

    public ArrayList<NaddTitleProgress> getNaddTitleProgress() {
        if (naddTitleProgress == null) {
            naddTitleProgress = new ArrayList<>();
        }
        return naddTitleProgress;
    }

    public void addNaddTitleProgress(NaddTitleProgress progress) {
        if (progress != null) {
            getNaddTitleProgress().add(progress);
        }
    }

    public void removeNaddTitleProgressById(String id) {
        getNaddTitleProgress().removeIf(progress -> progress.getId().equals(id));
    }

    public ArrayList<String> getSanctioningBodyOptions() {
        if (sanctioningBodyOptions == null) {
            sanctioningBodyOptions = new ArrayList<>();
        }
        return sanctioningBodyOptions;
    }

    public String findSanctioningBodyOption(String name) {
        return SanctioningBodyNames.findMatchingOption(getSanctioningBodyOptions(), name);
    }

    public String ensureSanctioningBodyOption(String name) {
        String normalized = SanctioningBodyNames.normalize(name);
        if (normalized.isEmpty()) {
            return "";
        }

        String existing = findSanctioningBodyOption(normalized);
        if (!existing.isEmpty()) {
            return existing;
        }

        getSanctioningBodyOptions().add(normalized);
        return normalized;
    }

    public void removeSanctioningBodyOption(String name) {
        String normalized = SanctioningBodyNames.normalize(name);
        if (normalized.isEmpty()) {
            return;
        }

        getSanctioningBodyOptions().removeIf(option -> SanctioningBodyNames.matches(option, normalized));
    }

    public void addRecord(PerformanceRecord record) {
        this.listOfRecords.add(record);
    }

    public void removeRecord(int index) {
        listOfRecords.remove(index);
    }

    public void addAchievement(Achievement achievement) {
        this.listOfAchievements.add(achievement);
    }

    public void clearAchievements() {
        this.listOfAchievements.clear();
    }

    public ArrayList<PerformanceRecord> getRecords() {
        return listOfRecords;
    }

    public String getDogName() {
        return dogName;
    }

    public int getAge() {
        return age;
    }

    public String getBreed() {
        return breed;
    }

    public String getPhotoPath() {
        return photoPath;
    }

    public ArrayList<Achievement> getListOfAchievements() {
        return listOfAchievements;
    }
    public ArrayList<PerformanceRecord> getListOfRecords() {
        return listOfRecords;
    }

    // Method to filter records by sport
    public ArrayList<PerformanceRecord> getRecordsBySport(SportType sportType) {
        ArrayList<PerformanceRecord> filteredRecords = new ArrayList<>();

        for (PerformanceRecord record : listOfRecords) {
            if (record.getSportType() == sportType) {
                filteredRecords.add(record);
            }
        }

        return filteredRecords;
    }

    public PerformanceRecord getBestRecord(SportType sportType) {
        ArrayList<PerformanceRecord> sportRecords = getRecordsBySport(sportType);

        if (sportRecords.isEmpty()) {
            return null;
        }

        PerformanceRecord bestRecord = sportRecords.get(0);

        for (PerformanceRecord record : sportRecords) {
            if (sportType.isHigherIsBetter()) {
                if (record.getScore() > bestRecord.getScore()) {
                    bestRecord = record;
                }
            } else {
                if (record.getScore() < bestRecord.getScore()) {
                    bestRecord = record;
                }
            }
        }

        return bestRecord;
    }

    public int getRecordCount() {
        return listOfRecords.size();
    }

    public int getAchievementCount() {
        return listOfAchievements.size();
    }

    public ArrayList<String> getExtraPhotoPaths() {
        return extraPhotoPaths;
    }

    public void addExtraPhotoPath(String photoPath) {
        extraPhotoPaths.add(photoPath);
    }

    public void removeExtraPhotoPath(String photoPath) {
        extraPhotoPaths.remove(photoPath);
    }

    public ArrayList<Goal> getGoals() {
        if (listOfGoals == null) {
            listOfGoals = new ArrayList<>();
        }
        return listOfGoals;
    }

    public void addGoal(Goal goal) {
        getGoals().add(goal);
    }

    public void removeGoal(Goal goal) {
        getGoals().remove(goal);
    }

    public void removeGoalById(String goalId) {
        getGoals().removeIf(goal -> goal.getId().equals(goalId));
    }

    public ArrayList<String> getFavoriteAchievementIds() {
        if (favoriteAchievementIds == null) {
            favoriteAchievementIds = new ArrayList<>();
        }
        return favoriteAchievementIds;
    }

    public void setFavoriteAchievements(ArrayList<String> ids) {
        favoriteAchievementIds = new ArrayList<>();
        if (ids == null) {
            return;
        }
        for (int slot = 0; slot < 2 && slot < ids.size(); slot++) {
            String id = ids.get(slot);
            if (id != null && !id.isBlank()) {
                while (favoriteAchievementIds.size() < slot) {
                    favoriteAchievementIds.add("");
                }
                favoriteAchievementIds.add(id);
            }
        }
        normalizeFavoriteSlots();
    }

    public void setFavoriteAtSlot(int slot, String achievementId) {
        if (slot < 0 || slot > 1) {
            return;
        }

        ArrayList<String> ids = getFavoriteAchievementIds();
        while (ids.size() < 2) {
            ids.add("");
        }

        if (achievementId != null && !achievementId.isBlank()) {
            int otherSlot = slot == 0 ? 1 : 0;
            if (achievementId.equals(ids.get(otherSlot))) {
                ids.set(otherSlot, "");
            }
            ids.set(slot, achievementId);
        } else {
            ids.set(slot, "");
        }

        normalizeFavoriteSlots();
    }

    private void normalizeFavoriteSlots() {
        if (favoriteAchievementIds == null) {
            favoriteAchievementIds = new ArrayList<>();
        }

        String slot0 = favoriteAchievementIds.size() > 0 ? favoriteAchievementIds.get(0) : "";
        String slot1 = favoriteAchievementIds.size() > 1 ? favoriteAchievementIds.get(1) : "";

        favoriteAchievementIds = new ArrayList<>();
        favoriteAchievementIds.add(slot0 == null ? "" : slot0);
        favoriteAchievementIds.add(slot1 == null ? "" : slot1);
    }

    public Achievement getFavoriteAchievement(int slot) {
        ArrayList<String> ids = getFavoriteAchievementIds();
        if (slot < 0 || slot > 1 || slot >= ids.size()) {
            return null;
        }

        String id = ids.get(slot);
        if (id == null || id.isBlank()) {
            return null;
        }

        for (Achievement achievement : listOfAchievements) {
            if (id.equals(achievement.getAchievementId())) {
                return achievement;
            }
            if (achievement.getType() != null && id.equals(achievement.getType().getId())) {
                return achievement;
            }
        }
        return null;
    }
}