import java.awt.*;
import java.awt.image.BufferedImage;

/**
 * Renders the existing performance graph off-screen for PDF export.
 */
public final class GraphImageRenderer {

    private GraphImageRenderer() {}

    public static BufferedImage render(Dog dog, SportType sportFilter, Integer seasonYear, int width, int height) {
        PerformanceGraphPanel panel = new PerformanceGraphPanel(dog);
        panel.setSportFilter(sportFilter);
        panel.setSeasonFilter(seasonYear);
        panel.setSize(width, height);
        panel.doLayout();

        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        Graphics2D g2 = image.createGraphics();
        g2.setColor(Color.WHITE);
        g2.fillRect(0, 0, width, height);
        panel.paint(g2);
        g2.dispose();

        return image;
    }
}
