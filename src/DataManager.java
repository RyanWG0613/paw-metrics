/*
 * @author Ryan Gordon
 * @version 03/28/2026
 *   Saves and loads dog data as a serialized list so all profiles persist between runs.
 * */

import java.io.*;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;

public class DataManager {

    /**
     * Writes all dogs atomically: data goes to a temp file first, then replaces the real file.
     * That way a crash mid-save is less likely to leave a broken half-written file.
     */
    public void saveDogs(ArrayList<Dog> dogs) {
        try {
            PawMetricsPaths.ensureDirectories();
        } catch (IOException e) {
            e.printStackTrace();
            return;
        }

        Path dataFile = PawMetricsPaths.getDataFile();
        Path tempFile = PawMetricsPaths.getAppDirectory().resolve("dogData.ser.tmp");

        try (OutputStream fileOut = Files.newOutputStream(tempFile);
             ObjectOutputStream out = new ObjectOutputStream(fileOut)) {
            out.writeObject(dogs);
            out.flush();

            try {
                Files.move(tempFile, dataFile,
                        StandardCopyOption.REPLACE_EXISTING,
                        StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(tempFile, dataFile, StandardCopyOption.REPLACE_EXISTING);
            }

            System.out.println("Dog data saved successfully to " + dataFile + ".");
        } catch (IOException e) {
            try {
                Files.deleteIfExists(tempFile);
            } catch (IOException cleanupError) {
                cleanupError.printStackTrace();
            }
            e.printStackTrace();
        }
    }

    /**
     * Loads dogs from disk. If there is no file yet, returns an empty list.
     * If the main file cannot be read, attempts recovery from the backup file.
     */
    @SuppressWarnings("unchecked")
    public ArrayList<Dog> loadDogs() {
        migrateLegacyDataIfNeeded();

        ArrayList<Dog> dogs = tryLoadFrom(PawMetricsPaths.getDataFile());
        if (dogs != null) {
            return dogs;
        }

        dogs = tryLoadFrom(PawMetricsPaths.getBackupFile());
        if (dogs != null) {
            System.out.println("Recovered dog data from backup file.");
            AchievementEngine engine = new AchievementEngine();
            for (Dog dog : dogs) {
                engine.recalculateAchievements(dog);
            }
            saveDogs(dogs);
            return dogs;
        }

        return new ArrayList<>();
    }

    private void migrateLegacyDataIfNeeded() {
        Path appDataFile = PawMetricsPaths.getDataFile();
        Path legacyDataFile = PawMetricsPaths.getLegacyDataFile();

        if (Files.exists(appDataFile) || !Files.exists(legacyDataFile)) {
            return;
        }

        try {
            PawMetricsPaths.ensureDirectories();
            Files.copy(legacyDataFile, appDataFile, StandardCopyOption.REPLACE_EXISTING);

            Path legacyBackup = PawMetricsPaths.getLegacyBackupFile();
            if (Files.exists(legacyBackup)) {
                Files.copy(legacyBackup, PawMetricsPaths.getBackupFile(), StandardCopyOption.REPLACE_EXISTING);
            }

            System.out.println("Migrated dog data to " + appDataFile + ".");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @SuppressWarnings("unchecked")
    private ArrayList<Dog> tryLoadFrom(Path dataFile) {
        if (!Files.exists(dataFile)) {
            return null;
        }

        try (InputStream fileIn = Files.newInputStream(dataFile);
             ObjectInputStream in = new ObjectInputStream(fileIn)) {
            ArrayList<Dog> dogs = (ArrayList<Dog>) in.readObject();
            System.out.println("Dog data loaded successfully from " + dataFile + ".");
            return dogs;
        } catch (IOException | ClassNotFoundException e) {
            e.printStackTrace();
            if (dataFile.equals(PawMetricsPaths.getDataFile())) {
                quarantineUnreadableSaveFile(dataFile);
                System.err.println("Could not read dog data file. Moved aside as backup.");
            }
            return null;
        }
    }

    private void quarantineUnreadableSaveFile(Path brokenFile) {
        Path backup = PawMetricsPaths.getBackupFile();
        try {
            Files.move(brokenFile, backup, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException renameError) {
            renameError.printStackTrace();
        }
    }
}
