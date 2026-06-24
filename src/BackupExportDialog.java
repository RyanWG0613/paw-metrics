import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.io.File;
import java.util.ArrayList;

/**
 * Lets the user export a portable backup zip of all PawMetrics data.
 */
public class BackupExportDialog {

    private BackupExportDialog() {}

    public static void show(Component parent, ArrayList<Dog> dogs) {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Export PawMetrics Backup");
        chooser.setSelectedFile(new File(BackupExportService.buildDefaultFileName()));
        chooser.setFileFilter(new FileNameExtensionFilter("PawMetrics backup (.zip)", "zip"));

        if (chooser.showSaveDialog(parent) != JFileChooser.APPROVE_OPTION) {
            return;
        }

        File outputFile = chooser.getSelectedFile();
        if (!outputFile.getName().toLowerCase().endsWith(".zip")) {
            outputFile = new File(outputFile.getAbsolutePath() + ".zip");
        }

        try {
            new BackupExportService().exportBackup(dogs, outputFile);
            JOptionPane.showMessageDialog(
                    parent,
                    "Backup saved successfully:\n" + outputFile.getAbsolutePath()
                            + "\n\nIncludes dogs.json, manifest.json, and bundled photos.",
                    "Backup Complete",
                    JOptionPane.INFORMATION_MESSAGE
            );
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(
                    parent,
                    "Could not create backup:\n" + ex.getMessage(),
                    "Backup Failed",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }
}
