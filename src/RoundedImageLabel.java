/*
 * @author Ryan Gordon
 * @version 03/30/2026
 *   This class should:
 *      Make it easy for all of my iamges to have a smooth, rounded border
 * */

import javax.swing.*;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;

public class RoundedImageLabel extends JLabel {
    private final Image image;
    private final int cornerRadius;

    public RoundedImageLabel(ImageIcon icon, int cornerRadius) {
        this.image = icon.getImage();
        this.cornerRadius = cornerRadius;
        setOpaque(false);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();

        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int size = Math.min(getWidth(), getHeight());
        int x = (getWidth() - size) / 2;
        int y = (getHeight() - size) / 2;

        Shape clip = new RoundRectangle2D.Float(x, y, size, size, cornerRadius, cornerRadius);
        g2.setClip(clip);

        g2.drawImage(image, x, y, size, size, this);

        g2.dispose();
    }
}
