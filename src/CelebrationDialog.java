import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.List;

/**
 * Full-screen style celebration when a dog earns a PB or unlocks a badge.
 */
public final class CelebrationDialog {

    private CelebrationDialog() {}

    public static void show(
            Component parent,
            Dog dog,
            boolean personalBest,
            PerformanceRecord record,
            List<Achievement> newUnlocks
    ) {
        JDialog dialog = new JDialog(
                SwingUtilities.getWindowAncestor(parent),
                "Great run!",
                Dialog.ModalityType.APPLICATION_MODAL
        );
        dialog.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);

        JPanel root = new RoundedPanel(28, new Color(18, 24, 38));
        root.setLayout(new BorderLayout(0, 16));
        root.setBorder(BorderFactory.createEmptyBorder(28, 32, 28, 32));

        JLabel headline = new JLabel(personalBest ? "New Personal Best!" : "Achievement Unlocked!");
        headline.setFont(new Font("Segoe UI", Font.BOLD, 28));
        headline.setForeground(new Color(255, 220, 120));
        headline.setHorizontalAlignment(SwingConstants.CENTER);

        JLabel dogLabel = new JLabel(dog.getDogName());
        dogLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        dogLabel.setForeground(Color.WHITE);
        dogLabel.setHorizontalAlignment(SwingConstants.CENTER);

        JPanel photoPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        photoPanel.setOpaque(false);
        photoPanel.add(buildPhotoLabel(dog));

        JTextArea detailsArea = new JTextArea();
        detailsArea.setEditable(false);
        detailsArea.setOpaque(false);
        detailsArea.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        detailsArea.setForeground(new Color(220, 225, 235));
        detailsArea.setLineWrap(true);
        detailsArea.setWrapStyleWord(true);
        detailsArea.setText(buildDetails(personalBest, record, newUnlocks));

        JButton continueButton = new JButton("Continue");
        continueButton.setFont(new Font("Segoe UI", Font.BOLD, 15));
        continueButton.addActionListener(e -> dialog.dispose());

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        buttonPanel.setOpaque(false);
        buttonPanel.add(continueButton);

        root.add(headline, BorderLayout.NORTH);
        root.add(photoPanel, BorderLayout.WEST);
        root.add(dogLabel, BorderLayout.CENTER);

        JPanel body = new JPanel(new BorderLayout(0, 12));
        body.setOpaque(false);
        body.add(detailsArea, BorderLayout.CENTER);
        body.add(buttonPanel, BorderLayout.SOUTH);

        root.add(body, BorderLayout.SOUTH);

        dialog.setContentPane(root);
        dialog.pack();
        dialog.setMinimumSize(new Dimension(460, 320));
        dialog.setLocationRelativeTo(parent);
        dialog.setVisible(true);
    }

    private static String buildDetails(
            boolean personalBest,
            PerformanceRecord record,
            List<Achievement> newUnlocks
    ) {
        StringBuilder details = new StringBuilder();

        if (personalBest && record != null) {
            details.append(record.getSportType().getDisplayName())
                    .append(" — ")
                    .append(formatScore(record.getScore()))
                    .append(" ")
                    .append(record.getSportType().getUnit())
                    .append("\nYou just beat your previous best. Keep pushing!");
        }

        if (newUnlocks != null && !newUnlocks.isEmpty()) {
            if (details.length() > 0) {
                details.append("\n\n");
            }
            details.append("New badge");
            if (newUnlocks.size() > 1) {
                details.append("s");
            }
            details.append(":\n");
            for (Achievement achievement : newUnlocks) {
                details.append("• ").append(achievement.getTitle()).append("\n");
            }
        }

        return details.toString().trim();
    }

    private static JLabel buildPhotoLabel(Dog dog) {
        String photoPath = dog.getPhotoPath();
        ImageIcon imageIcon = null;

        if (photoPath != null && !photoPath.trim().isEmpty()) {
            File photoFile = new File(photoPath);
            if (photoFile.exists()) {
                imageIcon = new ImageIcon(photoPath);
            }
        }

        if (imageIcon != null && imageIcon.getIconWidth() > 0) {
            Image originalImage = imageIcon.getImage();
            BufferedImage buffered = new BufferedImage(
                    originalImage.getWidth(null),
                    originalImage.getHeight(null),
                    BufferedImage.TYPE_INT_ARGB
            );
            Graphics2D g2 = buffered.createGraphics();
            g2.drawImage(originalImage, 0, 0, null);
            g2.dispose();

            int size = Math.min(buffered.getWidth(), buffered.getHeight());
            int x = (buffered.getWidth() - size) / 2;
            int y = (buffered.getHeight() - size) / 2;
            BufferedImage squareCrop = buffered.getSubimage(x, y, size, size);
            Image scaled = squareCrop.getScaledInstance(96, 96, Image.SCALE_SMOOTH);
            return new RoundedImageLabel(new ImageIcon(scaled), 20);
        }

        JLabel placeholder = new JLabel("🐾", SwingConstants.CENTER);
        placeholder.setFont(new Font("Segoe UI", Font.PLAIN, 42));
        placeholder.setPreferredSize(new Dimension(96, 96));
        return placeholder;
    }

    private static String formatScore(double score) {
        if (score == (long) score) {
            return String.valueOf((long) score);
        }
        return String.format("%.1f", score);
    }
}
