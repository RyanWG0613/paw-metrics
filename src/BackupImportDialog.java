import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.io.File;
import java.util.ArrayList;
import java.util.function.Consumer;

/**
 * Lets the user restore PawMetrics data from a portable backup zip.
 */
public class BackupImportDialog {

    private static final String[] MODE_OPTIONS = {
            "Replace all current data",
            "Merge with current data"
    };

    private BackupImportDialog() {}

    public static void show(Component parent, ArrayList<Dog> currentDogs, Consumer<ArrayList<Dog>> onSuccess) {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Restore PawMetrics Backup");
        chooser.setFileFilter(new FileNameExtensionFilter("PawMetrics backup (.zip)", "zip"));

        if (chooser.showOpenDialog(parent) != JFileChooser.APPROVE_OPTION) {
            return;
        }

        File backupFile = chooser.getSelectedFile();
        if (backupFile == null) {
            return;
        }

        String selectedMode = (String) JOptionPane.showInputDialog(
                parent,
                "How should this backup be applied?",
                "Restore Backup",
                JOptionPane.QUESTION_MESSAGE,
                null,
                MODE_OPTIONS,
                MODE_OPTIONS[0]
        );

        if (selectedMode == null) {
            return;
        }

        BackupImportService.ImportMode mode = selectedMode.equals(MODE_OPTIONS[1])
                ? BackupImportService.ImportMode.MERGE
                : BackupImportService.ImportMode.REPLACE;

        if (mode == BackupImportService.ImportMode.REPLACE) {
            int confirm = JOptionPane.showConfirmDialog(
                    parent,
                    "This will replace all current PawMetrics data with the backup.\n"
                            + "Consider exporting a backup first if you want to keep today's data.\n\nContinue?",
                    "Replace All Data?",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.WARNING_MESSAGE
            );
            if (confirm != JOptionPane.YES_OPTION) {
                return;
            }
        }

        try {
            BackupImportService.ImportResult result = new BackupImportService()
                    .importBackup(backupFile, mode, currentDogs);

            if (result.getDogs().isEmpty()) {
                JOptionPane.showMessageDialog(
                        parent,
                        "Restore completed, but no dogs are in PawMetrics now.",
                        "Restore Complete",
                        JOptionPane.INFORMATION_MESSAGE
                );
            } else {
                String message = "Backup restored successfully.\n"
                        + "Dogs imported: " + result.getImportedDogCount();
                if (mode == BackupImportService.ImportMode.MERGE && result.getSkippedDogCount() > 0) {
                    message += "\nSkipped duplicate names: " + result.getSkippedDogCount();
                }
                JOptionPane.showMessageDialog(
                        parent,
                        message,
                        "Restore Complete",
                        JOptionPane.INFORMATION_MESSAGE
                );
            }

            onSuccess.accept(result.getDogs());
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(
                    parent,
                    "Could not restore backup:\n" + ex.getMessage(),
                    "Restore Failed",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }
}
