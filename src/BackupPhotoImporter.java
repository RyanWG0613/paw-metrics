import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

/**
 * Extracts bundled backup photos into the local PawMetrics photos folder.
 */
public class BackupPhotoImporter {

    private final Map<String, String> zipPathToLocalPath = new HashMap<>();
    private final Map<String, Integer> fileNameCounts = new HashMap<>();

    public String importPhoto(ZipFile zipFile, String zipPhotoPath) throws IOException {
        if (zipPhotoPath == null || zipPhotoPath.isBlank()) {
            return "";
        }

        String normalized = zipPhotoPath.replace('\\', '/').trim();
        if (zipPathToLocalPath.containsKey(normalized)) {
            return zipPathToLocalPath.get(normalized);
        }

        ZipEntry entry = zipFile.getEntry(normalized);
        if (entry == null || entry.isDirectory()) {
            zipPathToLocalPath.put(normalized, "");
            return "";
        }

        PawMetricsPaths.ensureDirectories();

        String fileName = Path.of(normalized).getFileName().toString();
        Path destination = buildUniqueDestination(fileName);

        try (InputStream input = zipFile.getInputStream(entry)) {
            Files.copy(input, destination, StandardCopyOption.REPLACE_EXISTING);
        }

        String localPath = destination.toAbsolutePath().toString();
        zipPathToLocalPath.put(normalized, localPath);
        return localPath;
    }

    private Path buildUniqueDestination(String fileName) {
        String safeName = fileName.replaceAll("[^a-zA-Z0-9._-]", "_");
        if (safeName.isBlank()) {
            safeName = "photo.jpg";
        }

        int count = fileNameCounts.getOrDefault(safeName.toLowerCase(Locale.ROOT), 0);
        fileNameCounts.put(safeName.toLowerCase(Locale.ROOT), count + 1);

        Path photosDir = PawMetricsPaths.getPhotosDirectory();
        if (count == 0) {
            return photosDir.resolve(safeName);
        }

        int dot = safeName.lastIndexOf('.');
        if (dot > 0) {
            String base = safeName.substring(0, dot);
            String ext = safeName.substring(dot);
            return photosDir.resolve(base + "_" + count + ext);
        }

        return photosDir.resolve(safeName + "_" + count);
    }
}
