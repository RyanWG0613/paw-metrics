import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.io.File;

/**
 * Saves a printable PDF trial day sheet for a grouped event.
 */
public class TrialDaySheetExportDialog {

    private TrialDaySheetExportDialog() {}

    public static void show(Component parent, Dog dog, TrialGroup trialGroup) {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Export Trial Day Sheet");
        chooser.setSelectedFile(new File(TrialDaySheetExportService.buildDefaultFileName(dog, trialGroup)));
        chooser.setFileFilter(new FileNameExtensionFilter("PDF document (.pdf)", "pdf"));

        if (chooser.showSaveDialog(parent) != JFileChooser.APPROVE_OPTION) {
            return;
        }

        File outputFile = chooser.getSelectedFile();
        if (!outputFile.getName().toLowerCase().endsWith(".pdf")) {
            outputFile = new File(outputFile.getAbsolutePath() + ".pdf");
        }

        try {
            new TrialDaySheetExportService().exportTrialDaySheet(dog, trialGroup, outputFile);
            JOptionPane.showMessageDialog(
                    parent,
                    "Trial day sheet saved successfully:\n" + outputFile.getAbsolutePath(),
                    "Export Complete",
                    JOptionPane.INFORMATION_MESSAGE
            );
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(
                    parent,
                    "Could not export trial day sheet:\n" + ex.getMessage(),
                    "Export Failed",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }
}
