import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

/**
 * Exports a shareable PNG card for a dog.
 */
public class ShareCardExportService {

    public File exportShareCard(Dog dog, File outputFile) throws IOException {
        BufferedImage card = ShareCardRenderer.render(dog);
        ImageIO.write(card, "png", outputFile);
        return outputFile;
    }

    public static String buildDefaultFileName(Dog dog) {
        String name = dog.getDogName() == null ? "Dog" : dog.getDogName().trim();
        String safe = name.replaceAll("[^a-zA-Z0-9-_ ]", "").trim().replace(' ', '_');
        if (safe.isEmpty()) {
            safe = "Dog";
        }
        return safe + "_PawMetrics_Card.png";
    }
}
