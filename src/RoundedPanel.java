/*
 * @author Ryan Gordon
 * @version 03/30/2026
 *   This class should:
 *      Make it easy for all of my created panels to have a smooth, rounded border
 * */

import javax.swing.*;
import java.awt.*;

public class RoundedPanel extends JPanel {
    private final int cornerRadius;
    private final Color fillColor;

    public RoundedPanel(int cornerRadius, Color fillColor) {
        this.cornerRadius = cornerRadius;
        this.fillColor = fillColor;
        setOpaque(false);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // soft shadow
        g2.setColor(new Color(0, 0, 0, 24));
        g2.fillRoundRect(4, 4, getWidth() - 8, getHeight() - 8, cornerRadius, cornerRadius);

        // main panel
        g2.setColor(fillColor);
        g2.fillRoundRect(0, 0, getWidth() - 8, getHeight() - 8, cornerRadius, cornerRadius);

        g2.dispose();
        super.paintComponent(g);
    }
}
