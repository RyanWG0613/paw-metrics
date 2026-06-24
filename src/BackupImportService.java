import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;
import java.util.zip.ZipFile;

/**
 * Restores PawMetrics data from a portable backup zip.
 */
public class BackupImportService {

    public enum ImportMode {
        REPLACE,
        MERGE
    }

    public static final class ImportResult {
        private final ArrayList<Dog> dogs;
        private final int importedDogCount;
        private final int skippedDogCount;

        public ImportResult(ArrayList<Dog> dogs, int importedDogCount, int skippedDogCount) {
            this.dogs = dogs;
            this.importedDogCount = importedDogCount;
            this.skippedDogCount = skippedDogCount;
        }

        public ArrayList<Dog> getDogs() {
            return dogs;
        }

        public int getImportedDogCount() {
            return importedDogCount;
        }

        public int getSkippedDogCount() {
            return skippedDogCount;
        }
    }

    public ImportResult importBackup(File backupZip, ImportMode mode, ArrayList<Dog> currentDogs) throws IOException {
        if (backupZip == null || !backupZip.exists() || !backupZip.isFile()) {
            throw new IOException("Backup file not found.");
        }

        try (ZipFile zipFile = new ZipFile(backupZip)) {
            PortableJsonImporter.validateManifest(zipFile);

            BackupPhotoImporter photoImporter = new BackupPhotoImporter();
            PortableJsonImporter jsonImporter = new PortableJsonImporter(photoImporter);
            ArrayList<Dog> importedDogs = jsonImporter.importDogs(zipFile);

            ArrayList<Dog> result;
            int skipped = 0;

            if (mode == ImportMode.REPLACE) {
                result = importedDogs;
            } else {
                result = new ArrayList<>(currentDogs == null ? new ArrayList<>() : currentDogs);
                Set<String> existingNames = new HashSet<>();
                for (Dog dog : result) {
                    existingNames.add(normalizeName(dog.getDogName()));
                }

                for (Dog importedDog : importedDogs) {
                    String name = normalizeName(importedDog.getDogName());
                    if (existingNames.contains(name)) {
                        skipped++;
                        continue;
                    }
                    result.add(importedDog);
                    existingNames.add(name);
                }
            }

            new DataManager().saveDogs(result);
            return new ImportResult(result, importedDogs.size() - skipped, skipped);
        }
    }

    private String normalizeName(String name) {
        return name == null ? "" : name.trim().toLowerCase();
    }
}
