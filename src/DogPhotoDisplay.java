import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;

/**
 * Builds a static profile photo label for headers and cards.
 */
public final class DogPhotoDisplay {

    private DogPhotoDisplay() {}

    public static JComponent createPhotoLabel(Dog dog, int size, boolean circular) {
        int cornerRadius = circular ? size / 2 : size / 4;
        ImageIcon imageIcon = loadProfilePhotoIcon(dog.getPhotoPath(), size);

        if (imageIcon != null) {
            RoundedImageLabel label = new RoundedImageLabel(imageIcon, cornerRadius);
            label.setPreferredSize(new Dimension(size, size));
            label.setMinimumSize(new Dimension(size, size));
            label.setMaximumSize(new Dimension(size, size));
            return label;
        }

        JLabel placeholder = new JLabel("No Image", SwingConstants.CENTER);
        placeholder.setOpaque(true);
        placeholder.setBackground(new Color(235, 238, 244));
        placeholder.setForeground(new Color(120, 126, 140));
        placeholder.setFont(Theme.FONT_UI_13);
        placeholder.setPreferredSize(new Dimension(size, size));
        placeholder.setMinimumSize(new Dimension(size, size));
        placeholder.setMaximumSize(new Dimension(size, size));
        placeholder.setBorder(BorderFactory.createLineBorder(new Color(210, 214, 222), 1));
        return placeholder;
    }

    public static ImageIcon loadProfilePhotoIcon(String photoPath, int size) {
        if (photoPath == null || photoPath.trim().isEmpty()) {
            return null;
        }

        ImageIcon imageIcon = null;
        File photoFile = new File(photoPath);

        if (photoFile.exists()) {
            imageIcon = new ImageIcon(photoPath);
        } else {
            java.net.URL imageUrl = DogPhotoDisplay.class.getResource("/images/" + photoPath);
            if (imageUrl != null) {
                imageIcon = new ImageIcon(imageUrl);
            }
        }

        if (imageIcon == null || imageIcon.getIconWidth() <= 0) {
            return null;
        }

        Image originalImage = imageIcon.getImage();
        BufferedImage buffered = new BufferedImage(
                originalImage.getWidth(null),
                originalImage.getHeight(null),
                BufferedImage.TYPE_INT_ARGB
        );

        Graphics2D g2 = buffered.createGraphics();
        g2.drawImage(originalImage, 0, 0, null);
        g2.dispose();

        int cropSize = Math.min(buffered.getWidth(), buffered.getHeight());
        int x = (buffered.getWidth() - cropSize) / 2;
        int y = (buffered.getHeight() - cropSize) / 2;
        BufferedImage squareCrop = buffered.getSubimage(x, y, cropSize, cropSize);
        Image scaledImage = squareCrop.getScaledInstance(size, size, Image.SCALE_SMOOTH);
        return new ImageIcon(scaledImage);
    }
}
