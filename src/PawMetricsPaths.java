import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Stable app data locations in the user's home directory.
 */
public final class PawMetricsPaths {

    private static final String APP_FOLDER = "PawMetrics";
    private static final String DATA_FILE_NAME = "dogData.ser";
    private static final String BACKUP_FILE_NAME = DATA_FILE_NAME + ".unreadable.backup";
    private static final String PHOTOS_FOLDER = "photos";

    private PawMetricsPaths() {}

    public static Path getAppDirectory() {
        return Paths.get(System.getProperty("user.home"), APP_FOLDER);
    }

    public static Path getPhotosDirectory() {
        return getAppDirectory().resolve(PHOTOS_FOLDER);
    }

    public static Path getDataFile() {
        return getAppDirectory().resolve(DATA_FILE_NAME);
    }

    public static Path getBackupFile() {
        return getAppDirectory().resolve(BACKUP_FILE_NAME);
    }

    public static Path getLegacyDataFile() {
        return Paths.get(DATA_FILE_NAME);
    }

    public static Path getLegacyBackupFile() {
        return Paths.get(BACKUP_FILE_NAME);
    }

    public static void ensureDirectories() throws java.io.IOException {
        Files.createDirectories(getAppDirectory());
        Files.createDirectories(getPhotosDirectory());
    }
}
