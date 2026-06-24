import java.io.File;
import java.io.IOException;

/**
 * Exports a printable PDF trial day sheet for one grouped event.
 */
public class TrialDaySheetExportService {

    public File exportTrialDaySheet(Dog dog, TrialGroup trialGroup, File outputFile) throws IOException {
        new TrialDaySheetPdfExporter().export(dog, trialGroup, outputFile);
        return outputFile;
    }

    public static String buildDefaultFileName(Dog dog, TrialGroup trialGroup) {
        String dogName = dog.getDogName() == null ? "Dog" : dog.getDogName().trim();
        String eventName = trialGroup.getEventName() == null ? "Trial" : trialGroup.getEventName().trim();
        String safeDog = dogName.replaceAll("[^a-zA-Z0-9-_ ]", "").trim().replace(' ', '_');
        String safeEvent = eventName.replaceAll("[^a-zA-Z0-9-_ ]", "").trim().replace(' ', '_');
        if (safeDog.isEmpty()) {
            safeDog = "Dog";
        }
        if (safeEvent.isEmpty()) {
            safeEvent = "Trial";
        }
        return safeDog + "_" + safeEvent + "_TrialSheet.pdf";
    }
}
