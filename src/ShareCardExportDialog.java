import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;

/**
 * Saves a shareable PNG performance card with live preview.
 */
public class ShareCardExportDialog extends JDialog {

    private final Dog dog;
    private final Component parent;

    public ShareCardExportDialog(Component parent, Dog dog) {
        super(SwingUtilities.getWindowAncestor(parent), "Share Performance Card", ModalityType.APPLICATION_MODAL);
        this.parent = parent;
        this.dog = dog;

        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        buildDialog();
        pack();
        setMinimumSize(new Dimension(520, 640));
        setLocationRelativeTo(parent);
    }

    private void buildDialog() {
        JPanel root = new RoundedPanel(20, Color.WHITE);
        root.setLayout(new BorderLayout(0, 12));
        root.setBorder(BorderFactory.createEmptyBorder(20, 22, 20, 22));

        JLabel title = new JLabel("Athlete Card");
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));

        JLabel subtitle = new JLabel(
                "Preview your shareable athlete card, then save it as a PNG for social media or clubs."
        );
        subtitle.setFont(Theme.FONT_UI_13);
        subtitle.setForeground(new Color(105, 110, 125));

        JPanel header = new JPanel();
        header.setOpaque(false);
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.add(title);
        header.add(Box.createVerticalStrut(6));
        header.add(subtitle);

        BufferedImage cardImage = ShareCardRenderer.render(dog);
        int previewWidth = 360;
        int previewHeight = (int) ((double) cardImage.getHeight() / cardImage.getWidth() * previewWidth);
        Image scaled = cardImage.getScaledInstance(previewWidth, previewHeight, Image.SCALE_SMOOTH);
        JLabel previewLabel = new JLabel(new ImageIcon(scaled));
        previewLabel.setHorizontalAlignment(SwingConstants.CENTER);
        previewLabel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(225, 228, 235)),
                BorderFactory.createEmptyBorder(8, 8, 8, 8)
        ));

        JScrollPane previewScroll = new JScrollPane(previewLabel);
        previewScroll.setBorder(null);
        previewScroll.setPreferredSize(new Dimension(previewWidth + 24, Math.min(420, previewHeight + 16)));
        previewScroll.getVerticalScrollBar().setUnitIncrement(16);

        JButton saveButton = new JButton("Save PNG...");
        saveButton.setFont(new Font("Segoe UI", Font.BOLD, 14));
        saveButton.addActionListener(e -> runExport());

        JButton cancelButton = new JButton("Close");
        cancelButton.addActionListener(e -> dispose());

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        buttons.setOpaque(false);
        buttons.add(cancelButton);
        buttons.add(saveButton);

        root.add(header, BorderLayout.NORTH);
        root.add(previewScroll, BorderLayout.CENTER);
        root.add(buttons, BorderLayout.SOUTH);
        setContentPane(root);
    }

    private void runExport() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Save Share Card");
        chooser.setSelectedFile(new java.io.File(ShareCardExportService.buildDefaultFileName(dog)));
        chooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("PNG images", "png"));

        if (chooser.showSaveDialog(parent) != JFileChooser.APPROVE_OPTION) {
            return;
        }

        java.io.File outputFile = chooser.getSelectedFile();
        if (!outputFile.getName().toLowerCase().endsWith(".png")) {
            outputFile = new java.io.File(outputFile.getAbsolutePath() + ".png");
        }

        try {
            new ShareCardExportService().exportShareCard(dog, outputFile);
            JOptionPane.showMessageDialog(
                    parent,
                    "Share card saved successfully:\n" + outputFile.getAbsolutePath(),
                    "Export Complete",
                    JOptionPane.INFORMATION_MESSAGE
            );
            dispose();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(
                    parent,
                    "Could not export share card:\n" + ex.getMessage(),
                    "Export Failed",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    public static void show(Component parent, Dog dog) {
        ShareCardExportDialog dialog = new ShareCardExportDialog(parent, dog);
        dialog.setVisible(true);
    }
}
