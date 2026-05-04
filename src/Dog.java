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

    // Fields
    private String dogName;
    private String breed;
    private int age;
    private String photoPath;

    private String sex;
    private String birthday;
    private String height;
    private String about;

    private ArrayList<PerformanceRecord> listOfRecords;
    private ArrayList<Achievement> listOfAchievements;

    private ArrayList<String> extraPhotoPaths;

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

    public void addRecord(PerformanceRecord record) {
        this.listOfRecords.add(record);
    }

    public void removeRecord(int index) {
        listOfRecords.remove(index);
    }

    public void addAchievement(Achievement achievement) {
        this.listOfAchievements.add(achievement);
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
}