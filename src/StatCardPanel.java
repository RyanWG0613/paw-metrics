/*
 * @author Ryan Gordon
 * @version 03/30/2026
 *   Reusable dashboard ribbon stat card with a bookmark-style V notch.
 * */

import javax.swing.*;
import java.awt.*;
import java.awt.geom.Path2D;

public class StatCardPanel extends JPanel {
    private static final int STANDARD_NOTCH_DEPTH = 16;
    private static final int HERO_NOTCH_DEPTH = 18;

    private final Color fillColor;
    private final Color accentColor;
    private final boolean heroSize;

    public StatCardPanel(Color fillColor, Color accentColor) {
        this(fillColor, accentColor, false);
    }

    public StatCardPanel(Color fillColor, Color accentColor, boolean heroSize) {
        this.fillColor = fillColor;
        this.accentColor = accentColor;
        this.heroSize = heroSize;
        setOpaque(false);
    }

    public boolean isHeroSize() {
        return heroSize;
    }

    public int getNotchDepth() {
        return heroSize ? HERO_NOTCH_DEPTH : STANDARD_NOTCH_DEPTH;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);

        int inset = heroSize ? 5 : 4;
        int x = inset;
        int y = inset;
        int width = Math.max(0, getWidth() - (inset * 2) - 1);
        int height = Math.max(0, getHeight() - (inset * 2) - 1);
        int cornerRadius = heroSize ? 14 : 12;
        int notchDepth = getNotchDepth();
        int notchHalfWidth = Math.max(10, width / (heroSize ? 5 : 6));

        Shape ribbonShape = buildRibbonShape(x, y, width, height, cornerRadius, notchDepth, notchHalfWidth);

        g2.setClip(0, 0, getWidth(), getHeight());

        // Soft shadow beneath the ribbon tail
        g2.setComposite(AlphaComposite.SrcOver);
        g2.setColor(new Color(0, 0, 0, heroSize ? 34 : 28));
        g2.fill(buildRibbonShape(
                x + 1,
                y + 5,
                width,
                height,
                cornerRadius,
                notchDepth,
                notchHalfWidth
        ));

        // Main surface (subtle tinted gradient)
        Color tintTop = mix(fillColor, accentColor, heroSize ? 0.12f : 0.10f);
        Color tintBottom = mix(fillColor, accentColor, heroSize ? 0.05f : 0.04f);
        g2.setPaint(new GradientPaint(x, y, tintTop, x, y + height, tintBottom));
        g2.fill(ribbonShape);

        // Top lighting highlight
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, heroSize ? 0.20f : 0.18f));
        g2.setPaint(new GradientPaint(
                x,
                y,
                Color.WHITE,
                x,
                y + Math.min(heroSize ? 88 : 72, height),
                new Color(255, 255, 255, 0)
        ));
        g2.fill(ribbonShape);
        g2.setComposite(AlphaComposite.SrcOver);

        // Accent bar clipped to ribbon body
        Shape oldClip = g2.getClip();
        g2.setClip(ribbonShape);

        int barHeight = heroSize ? 8 : 7;
        Color barTop = brighten(accentColor, 1.10f);
        Color barBottom = darken(accentColor, 0.90f);
        g2.setPaint(new GradientPaint(x, y, barTop, x, y + barHeight, barBottom));
        g2.fillRect(x, y, width, barHeight);

        g2.setClip(oldClip);

        // Outer border
        g2.setColor(new Color(0, 0, 0, heroSize ? 42 : 36));
        g2.setStroke(new BasicStroke(1f));
        g2.draw(ribbonShape);

        g2.dispose();
    }

    static Shape buildRibbonShape(
            int x,
            int y,
            int width,
            int height,
            int cornerRadius,
            int notchDepth,
            int notchHalfWidth
    ) {
        int r = Math.min(cornerRadius, Math.min(width / 2, height / 4));
        int bodyBottom = y + height - notchDepth;
        int centerX = x + width / 2;

        Path2D ribbon = new Path2D.Float();
        ribbon.moveTo(x + r, y);
        ribbon.lineTo(x + width - r, y);
        ribbon.quadTo(x + width, y, x + width, y + r);
        ribbon.lineTo(x + width, bodyBottom - r);
        ribbon.quadTo(x + width, bodyBottom, x + width - r, bodyBottom);
        ribbon.lineTo(centerX + notchHalfWidth, bodyBottom);
        ribbon.lineTo(centerX, y + height);
        ribbon.lineTo(centerX - notchHalfWidth, bodyBottom);
        ribbon.lineTo(x + r, bodyBottom);
        ribbon.quadTo(x, bodyBottom, x, bodyBottom - r);
        ribbon.lineTo(x, y + r);
        ribbon.quadTo(x, y, x + r, y);
        ribbon.closePath();
        return ribbon;
    }

    private static Color mix(Color a, Color b, float t) {
        float clamped = Math.max(0f, Math.min(1f, t));
        int r = (int) (a.getRed() * (1f - clamped) + b.getRed() * clamped);
        int g = (int) (a.getGreen() * (1f - clamped) + b.getGreen() * clamped);
        int bl = (int) (a.getBlue() * (1f - clamped) + b.getBlue() * clamped);
        return new Color(r, g, bl, a.getAlpha());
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
