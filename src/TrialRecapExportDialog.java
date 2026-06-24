import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.io.File;

/**
 * Saves a PNG trial recap for a grouped event.
 */
public class TrialRecapExportDialog {

    private TrialRecapExportDialog() {}

    public static void show(Component parent, Dog dog, TrialGroup trialGroup) {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Export Trial Recap");
        chooser.setSelectedFile(new File(TrialRecapExportService.buildDefaultFileName(dog, trialGroup)));
        chooser.setFileFilter(new FileNameExtensionFilter("PNG image (.png)", "png"));

        if (chooser.showSaveDialog(parent) != JFileChooser.APPROVE_OPTION) {
            return;
        }

        File outputFile = chooser.getSelectedFile();
        if (!outputFile.getName().toLowerCase().endsWith(".png")) {
            outputFile = new File(outputFile.getAbsolutePath() + ".png");
        }

        try {
            new TrialRecapExportService().exportTrialRecap(dog, trialGroup, outputFile);
            JOptionPane.showMessageDialog(
                    parent,
                    "Trial recap saved successfully:\n" + outputFile.getAbsolutePath(),
                    "Export Complete",
                    JOptionPane.INFORMATION_MESSAGE
            );
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(
                    parent,
                    "Could not export trial recap:\n" + ex.getMessage(),
                    "Export Failed",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }
}
