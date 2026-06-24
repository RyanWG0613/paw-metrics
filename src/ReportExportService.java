import java.io.File;
import java.io.IOException;

/**
 * Orchestrates report data building and PDF export.
 */
public class ReportExportService {

    private final ReportDataBuilder dataBuilder = new ReportDataBuilder();
    private final DogReportPdfExporter pdfExporter = new DogReportPdfExporter();

    public File exportReport(Dog dog, ReportConfig config) throws IOException {
        if (config.getOutputFile() == null) {
            throw new IOException("Output file is required.");
        }

        DogReportData reportData = dataBuilder.build(dog, config);
        pdfExporter.export(reportData, config.getOutputFile());
        return config.getOutputFile();
    }

    public static String buildDefaultFileName(Dog dog) {
        String name = dog.getDogName() == null ? "Dog" : dog.getDogName().trim();
        String safe = name.replaceAll("[^a-zA-Z0-9-_ ]", "").trim().replace(' ', '_');
        if (safe.isEmpty()) {
            safe = "Dog";
        }
        return safe + "_PawMetrics_Report.pdf";
    }
}
