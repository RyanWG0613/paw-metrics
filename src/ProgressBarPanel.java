import javax.swing.*;
import java.awt.*;

/**
 * Simple rounded progress bar for goals and achievements.
 */
public class ProgressBarPanel extends JComponent {

    private double percent;
    private Color fillColor;
    private Color trackColor;

    public ProgressBarPanel(double percent, Color fillColor) {
        this.percent = Math.max(0, Math.min(100, percent));
        this.fillColor = fillColor;
        this.trackColor = new Color(230, 233, 240);
        setPreferredSize(new Dimension(10, 10));
        setMinimumSize(new Dimension(80, 10));
    }

    public void setPercent(double percent) {
        this.percent = Math.max(0, Math.min(100, percent));
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int arc = getHeight();
        g2.setColor(trackColor);
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), arc, arc);

        int fillWidth = (int) Math.round(getWidth() * (percent / 100.0));
        if (fillWidth > 0) {
            g2.setColor(fillColor);
            g2.fillRoundRect(0, 0, Math.max(fillWidth, arc), getHeight(), arc, arc);
        }

        g2.dispose();
    }
}
