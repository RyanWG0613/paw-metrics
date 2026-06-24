import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Maps local photo paths to stable zip entry paths like photos/motz_abc.jpg.
 */
public class BackupPhotoRegistry {

    private final Map<String, String> sourceToZipPath = new LinkedHashMap<>();
    private final Map<String, Integer> fileNameCounts = new LinkedHashMap<>();

    public String register(String sourcePath) {
        if (sourcePath == null || sourcePath.trim().isEmpty()) {
            return "";
        }

        String normalized = sourcePath.trim();
        if (sourceToZipPath.containsKey(normalized)) {
            return sourceToZipPath.get(normalized);
        }

        File file = new File(normalized);
        if (!file.exists() || !file.isFile()) {
            sourceToZipPath.put(normalized, "");
            return "";
        }

        String zipPath = buildUniqueZipPath(file.getName());
        sourceToZipPath.put(normalized, zipPath);
        return zipPath;
    }

    public Map<String, String> getPhotoEntries() {
        return sourceToZipPath;
    }

    public Path resolveSourcePath(String sourcePath) {
        return Path.of(sourcePath);
    }

    private String buildUniqueZipPath(String fileName) {
        String safeName = fileName.replaceAll("[^a-zA-Z0-9._-]", "_");
        if (safeName.isBlank()) {
            safeName = "photo.jpg";
        }

        int count = fileNameCounts.getOrDefault(safeName, 0);
        fileNameCounts.put(safeName, count + 1);

        if (count == 0) {
            return "photos/" + safeName;
        }

        int dot = safeName.lastIndexOf('.');
        if (dot > 0) {
            String base = safeName.substring(0, dot);
            String ext = safeName.substring(dot);
            return "photos/" + base + "_" + count + ext;
        }

        return "photos/" + safeName + "_" + count;
    }
}
