/*
 * @author Ryan Gordon
 * @version 03/30/2026
 *   This class should:
 *      Create the design for the dashboard stat cards
 * */

import javax.swing.*;
import java.awt.*;

public class StatCardPanel extends JPanel {
    private final int cornerRadius;
    private final Color fillColor;
    private final Color accentColor;

    public StatCardPanel(int cornerRadius, Color fillColor, Color accentColor) {
        this.cornerRadius = cornerRadius;
        this.fillColor = fillColor;
        this.accentColor = accentColor;
        setOpaque(false);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int inset = 3;
        int x = inset;
        int y = inset;
        int width = getWidth() - (inset * 2) - 1;
        int height = getHeight() - (inset * 2) - 1;

        Shape cardShape = new java.awt.geom.RoundRectangle2D.Float(
                x, y, width, height, cornerRadius, cornerRadius
        );

        // Keep all painting inside this component only
        g2.setClip(0, 0, getWidth(), getHeight());

        // Very subtle shadow, but ONLY inside the bounds
        g2.setColor(new Color(0, 0, 0, 10));
        g2.fill(new java.awt.geom.RoundRectangle2D.Float(
                x,
                y + 2,
                width,
                height - 1,
                cornerRadius,
                cornerRadius
        ));

        // Main card
        Color base = accentColor; // your existing color (green, blue, etc.)

        Color tinted = new Color(
                base.getRed(),
                base.getGreen(),
                base.getBlue(),
                60 // VERY low alpha (0–255)
        );

        g2.setColor(tinted);
        g2.fill(cardShape);

        g2.setColor(new Color(255, 255, 255, 180));
        g2.fill(cardShape);

        // Accent bars clipped to the rounded card
        Shape oldClip = g2.getClip();
        g2.setClip(cardShape);

        g2.setColor(accentColor);
        g2.fillRect(x, y, width, 6);                 // top bar
        g2.fillRect(x, y + height - 6, width, 6);   // bottom bar

        g2.setClip(oldClip);

        // Outer rounded border around everything
        g2.setColor(new Color(
                accentColor.getRed(),
                accentColor.getGreen(),
                accentColor.getBlue(),
                70
        ));
        g2.setStroke(new BasicStroke(1.1f));
        g2.draw(cardShape);

        g2.dispose();
    }
}
