/*
 * @author Ryan Gordon
 * @version 03/30/2026
 *   This class should:
 *      Make it easy for all of my created panels to have a smooth, rounded border
 * */

import javax.swing.*;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;

public class RoundedPanel extends JPanel {
    private final int cornerRadius;
    private Color fillColor;
    private boolean hoverHighlight;

    public RoundedPanel(int cornerRadius, Color fillColor) {
        this.cornerRadius = cornerRadius;
        this.fillColor = fillColor;
        setOpaque(false);
    }

    public void setFillColor(Color fillColor) {
        if (fillColor == null) {
            return;
        }
        this.fillColor = fillColor;
        repaint();
    }

    public void setHoverHighlight(boolean hoverHighlight) {
        this.hoverHighlight = hoverHighlight;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int shadowInset = 6;   // larger inset = softer/stronger shadow
        int shadowOffsetY = 5;
        int strokeInset = 2;

        int w = getWidth();
        int h = getHeight();

        int panelX = strokeInset;
        int panelY = strokeInset;
        int panelW = Math.max(0, w - (strokeInset * 2));
        int panelH = Math.max(0, h - (strokeInset * 2));

        Shape panelShape = new RoundRectangle2D.Float(
                panelX,
                panelY,
                panelW,
                panelH,
                cornerRadius,
                cornerRadius
        );

        // Soft shadow (slightly larger + below the panel)
        g2.setComposite(AlphaComposite.SrcOver);
        g2.setColor(new Color(0, 0, 0, 42));
        g2.fillRoundRect(
                panelX + shadowInset / 2,
                panelY + shadowOffsetY,
                Math.max(0, panelW - shadowInset),
                Math.max(0, panelH - shadowInset),
                cornerRadius,
                cornerRadius
        );

        // Main surface (subtle vertical gradient for depth)
        Color top = brighten(fillColor, 1.06f);
        Color bottom = darken(fillColor, 0.96f);
        g2.setPaint(new GradientPaint(panelX, panelY, top, panelX, panelY + panelH, bottom));
        g2.fill(panelShape);

        // Very subtle highlight near the top edge (premium "lighting")
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.20f));
        g2.setPaint(new GradientPaint(
                panelX,
                panelY,
                Color.WHITE,
                panelX,
                panelY + Math.min(60, panelH),
                new Color(255, 255, 255, 0)
        ));
        g2.fill(panelShape);

        // Border highlight (helps separation on light backgrounds)
        g2.setComposite(AlphaComposite.SrcOver);
        g2.setColor(hoverHighlight ? new Color(0, 0, 0, 58) : new Color(0, 0, 0, 35));
        g2.setStroke(new BasicStroke(1f));
        g2.draw(panelShape);

        g2.dispose();
    }

    private static Color brighten(Color c, float factor) {
        return new Color(
                clamp((int) (c.getRed() * factor)),
                clamp((int) (c.getGreen() * factor)),
                clamp((int) (c.getBlue() * factor)),
                c.getAlpha()
        );
    }

    private static Color darken(Color c, float factor) {
        return new Color(
                clamp((int) (c.getRed() * factor)),
                clamp((int) (c.getGreen() * factor)),
                clamp((int) (c.getBlue() * factor)),
                c.getAlpha()
        );
    }

    private static int clamp(int v) {
        return Math.max(0, Math.min(255, v));
    }
}
