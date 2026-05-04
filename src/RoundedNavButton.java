/*
 * @author Ryan Gordon
 * @version 03/30/2026
 *   This class should:
 *      Make it easy for all of my created tabs to have a smooth, rounded border
 * */

import javax.swing.*;
import java.awt.*;

public class RoundedNavButton extends JButton {
    private boolean selected;

    public RoundedNavButton(String text) {
        super(text);
        setFocusPainted(false);
        setBorderPainted(false);
        setContentAreaFilled(false);
        setOpaque(false);
        setFont(new Font("Segoe UI", Font.PLAIN, 13));
        setMargin(new Insets(4, 10, 4, 10));
        setForeground(new Color(35, 35, 35));
        setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    public void setSelectedTab(boolean selected) {
        this.selected = selected;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        if (selected) {
            g2.setColor(new Color(40, 102, 196));
        } else {
            g2.setColor(new Color(245, 245, 245));
        }

        g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);

        setForeground(selected ? Color.WHITE : new Color(35, 35, 35));

        g2.dispose();
        super.paintComponent(g);
    }
}
