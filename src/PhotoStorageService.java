import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Locale;
import java.util.UUID;

/**
 * Copies uploaded photos into the PawMetrics app data folder so paths stay valid.
 */
public class PhotoStorageService {

    public String importPhoto(File sourceFile, String dogName) throws IOException {
        if (sourceFile == null || !sourceFile.exists()) {
            throw new IOException("Photo file not found.");
        }

        PawMetricsPaths.ensureDirectories();

        String extension = getExtension(sourceFile.getName());
        String safeDogName = sanitizeName(dogName);
        String fileName = safeDogName + "_" + UUID.randomUUID().toString().substring(0, 8) + extension;
        Path destination = PawMetricsPaths.getPhotosDirectory().resolve(fileName);

        Files.copy(sourceFile.toPath(), destination, StandardCopyOption.REPLACE_EXISTING);
        return destination.toAbsolutePath().toString();
    }

    private String getExtension(String fileName) {
        int dot = fileName.lastIndexOf('.');
        if (dot < 0 || dot == fileName.length() - 1) {
            return ".jpg";
        }
        return fileName.substring(dot).toLowerCase(Locale.ROOT);
    }

    private String sanitizeName(String name) {
        if (name == null || name.isBlank()) {
            return "dog";
        }
        String safe = name.trim().replaceAll("[^a-zA-Z0-9-_ ]", "").replace(' ', '_');
        return safe.isEmpty() ? "dog" : safe;
    }
}
