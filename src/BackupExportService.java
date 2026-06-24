import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Map;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

/**
 * Exports a portable PawMetrics backup zip with JSON data and bundled photos.
 */
public class BackupExportService {

    public File exportBackup(ArrayList<Dog> dogs, File outputZip) throws IOException {
        if (dogs == null) {
            throw new IOException("No dog data to export.");
        }
        if (outputZip == null) {
            throw new IOException("Output file is required.");
        }

        BackupPhotoRegistry photoRegistry = new BackupPhotoRegistry();
        PortableJsonExporter jsonExporter = new PortableJsonExporter(photoRegistry);

        String manifestJson = PortableJsonExporter.buildManifest(dogs.size());
        String dogsJson = jsonExporter.toJson(dogs);

        File parent = outputZip.getParentFile();
        if (parent != null) {
            Files.createDirectories(parent.toPath());
        }

        try (ZipOutputStream zipOut = new ZipOutputStream(new FileOutputStream(outputZip))) {
            writeTextEntry(zipOut, "manifest.json", manifestJson);
            writeTextEntry(zipOut, "dogs.json", dogsJson);
            writePhotos(zipOut, photoRegistry);
        }

        return outputZip;
    }

    private void writePhotos(ZipOutputStream zipOut, BackupPhotoRegistry photoRegistry) throws IOException {
        for (Map.Entry<String, String> entry : photoRegistry.getPhotoEntries().entrySet()) {
            String sourcePath = entry.getKey();
            String zipPath = entry.getValue();

            if (zipPath == null || zipPath.isBlank()) {
                continue;
            }

            Path source = photoRegistry.resolveSourcePath(sourcePath);
            if (!Files.exists(source)) {
                continue;
            }

            ZipEntry photoEntry = new ZipEntry(zipPath);
            zipOut.putNextEntry(photoEntry);
            Files.copy(source, zipOut);
            zipOut.closeEntry();
        }
    }

    private void writeTextEntry(ZipOutputStream zipOut, String entryName, String content) throws IOException {
        ZipEntry entry = new ZipEntry(entryName);
        zipOut.putNextEntry(entry);
        zipOut.write(content.getBytes(StandardCharsets.UTF_8));
        zipOut.closeEntry();
    }

    public static String buildDefaultFileName() {
        return "PawMetrics_Backup.zip";
    }
}
