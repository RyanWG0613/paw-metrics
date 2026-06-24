import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.swing.ImageIcon;

/**
 * Loads dog profile photos for report export.
 */
public final class ReportImageLoader {

    private ReportImageLoader() {}

    public static BufferedImage loadDogPhoto(Dog dog, int targetSize) {
        String photoPath = dog.getPhotoPath();
        if (photoPath == null || photoPath.trim().isEmpty()) {
            return null;
        }

        File photoFile = new File(photoPath);
        ImageIcon icon = null;

        if (photoFile.exists()) {
            icon = new ImageIcon(photoPath);
        } else {
            java.net.URL imageUrl = ReportImageLoader.class.getResource("/images/" + photoPath);
            if (imageUrl != null) {
                icon = new ImageIcon(imageUrl);
            }
        }

        if (icon == null || icon.getIconWidth() <= 0) {
            return null;
        }

        return squareCropAndScale(icon.getImage(), targetSize);
    }

    private static BufferedImage squareCropAndScale(Image originalImage, int targetSize) {
        BufferedImage buffered = new BufferedImage(
                originalImage.getWidth(null),
                originalImage.getHeight(null),
                BufferedImage.TYPE_INT_RGB
        );

        Graphics2D g2 = buffered.createGraphics();
        g2.setColor(Color.WHITE);
        g2.fillRect(0, 0, buffered.getWidth(), buffered.getHeight());
        g2.drawImage(originalImage, 0, 0, null);
        g2.dispose();

        int size = Math.min(buffered.getWidth(), buffered.getHeight());
        int x = (buffered.getWidth() - size) / 2;
        int y = (buffered.getHeight() - size) / 2;
        BufferedImage squareCrop = buffered.getSubimage(x, y, size, size);

        BufferedImage scaled = new BufferedImage(targetSize, targetSize, BufferedImage.TYPE_INT_RGB);
        Graphics2D g2Scale = scaled.createGraphics();
        g2Scale.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g2Scale.drawImage(squareCrop, 0, 0, targetSize, targetSize, null);
        g2Scale.dispose();

        return scaled;
    }
}
