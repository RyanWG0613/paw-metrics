/*
* @author Ryan Gordon
* @version 03/31/2026
*   This class should:
*       Create a pulsing, indicator symbol to place beside the status value
* */

import javax.swing.*;
import java.awt.*;

public class StatusIndicator extends JComponent {

    private final Color coreColor;
    private final boolean animate;
    private float glowPhase = 0.0f;
    private boolean growing = true;

    public StatusIndicator() {
        this(new Color(82, 225, 132), true);
    }

    public StatusIndicator(Color coreColor, boolean animate) {
        this.coreColor = coreColor != null ? coreColor : new Color(82, 225, 132);
        this.animate = animate;
        setOpaque(false);
        setPreferredSize(new Dimension(16, 16));

        if (this.animate) {
            Timer timer = new Timer(40, e -> {
                if (growing) {
                    glowPhase += 0.03f;
                    if (glowPhase >= 1.0f) {
                        glowPhase = 1.0f;
                        growing = false;
                    }
                } else {
                    glowPhase -= 0.03f;
                    if (glowPhase <= 0.0f) {
                        glowPhase = 0.0f;
                        growing = true;
                    }
                }
                repaint();
            });
            timer.start();
        } else {
            glowPhase = 0.55f;
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int w = getWidth();
        int h = getHeight();
        int centerX = w / 2;
        int centerY = h / 2;

        int glowSize = 9 + (int) (glowPhase * 4);
        int glowAlpha = 42 + (int) (glowPhase * 55);
        g2.setColor(new Color(coreColor.getRed(), coreColor.getGreen(), coreColor.getBlue(), glowAlpha));
        g2.fillOval(centerX - glowSize / 2, centerY - glowSize / 2, glowSize, glowSize);

        int coreSize = 7;
        g2.setColor(coreColor);
        g2.fillOval(centerX - coreSize / 2, centerY - coreSize / 2, coreSize, coreSize);

        g2.setColor(new Color(255, 255, 255, 180));
        g2.fillOval(centerX - 2, centerY - 2, 2, 2);

        g2.dispose();
    }
}
