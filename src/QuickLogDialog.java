import javax.swing.*;
import java.awt.*;

/**
 * Dialog for logging a run quickly from the nav bar.
 */
public class QuickLogDialog {

    private QuickLogDialog() {}

    public static void show(Component parent, Dog dog, PawMetricsFrame parentFrame) {
        Window window = SwingUtilities.getWindowAncestor(parent);
        JDialog dialog = new JDialog(window instanceof Frame ? (Frame) window : null, "Quick Log", true);
        dialog.setLayout(new BorderLayout());
        dialog.setMinimumSize(new Dimension(680, 320));

        QuickLogPanel panel = new QuickLogPanel(dog, parentFrame);
        panel.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        panel.setOnSuccess(() -> {
            parentFrame.refreshAfterRecordSaved();
            dialog.dispose();
        });

        dialog.add(panel, BorderLayout.CENTER);
        dialog.pack();
        dialog.setLocationRelativeTo(parent);
        dialog.setVisible(true);
    }
}
