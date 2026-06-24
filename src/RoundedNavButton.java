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
    private boolean hovered;
    private boolean uniformTab;
    private Insets tabPadding = new Insets(8, 20, 8, 20);
    private Dimension uniformSize;
    private Dimension actionSize;

    public RoundedNavButton(String text) {
        super(text);
        setFocusPainted(false);
        setBorderPainted(false);
        setContentAreaFilled(false);
        setOpaque(false);
        setFont(Theme.FONT_UI_13);
        setMargin(new Insets(0, 0, 0, 0));
        setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
        setForeground(Theme.BTN_TEXT_MUTED);
        setCursor(new Cursor(Cursor.HAND_CURSOR));

        addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent e) {
                hovered = true;
                repaint();
            }

            @Override
            public void mouseExited(java.awt.event.MouseEvent e) {
                hovered = false;
                repaint();
            }
        });
    }

    public void setSelectedTab(boolean selected) {
        this.selected = selected;
        repaint();
    }

    /** Same width/height for main nav tabs, sized to the widest label. */
    public static void applyUniformTabSizes(RoundedNavButton... tabs) {
        if (tabs.length == 0) {
            return;
        }

        Insets padding = new Insets(8, 20, 8, 20);
        Font font = tabs[0].getFont();
        FontMetrics metrics = tabs[0].getFontMetrics(font);

        int maxTextWidth = 0;
        for (RoundedNavButton tab : tabs) {
            maxTextWidth = Math.max(maxTextWidth, metrics.stringWidth(tab.getText()));
        }

        int width = maxTextWidth + padding.left + padding.right;
        int height = metrics.getAscent() + metrics.getDescent() + padding.top + padding.bottom;
        Dimension size = new Dimension(width, height);

        for (RoundedNavButton tab : tabs) {
            tab.uniformTab = true;
            tab.tabPadding = padding;
            tab.uniformSize = size;
            tab.setPreferredSize(size);
            tab.setMinimumSize(size);
            tab.setHorizontalAlignment(SwingConstants.CENTER);
        }
    }

    /** Sizes action buttons like "+ Add Dog" to match nav tab height. */
    public void applyActionButtonSize() {
        Insets padding = new Insets(8, 22, 8, 22);
        FontMetrics metrics = getFontMetrics(getFont());
        int width = metrics.stringWidth(getText()) + padding.left + padding.right;
        int height = Math.max(36, metrics.getAscent() + metrics.getDescent() + padding.top + padding.bottom);
        actionSize = new Dimension(width, height);
        setPreferredSize(actionSize);
        setMinimumSize(actionSize);
    }

    @Override
    public Dimension getPreferredSize() {
        if (uniformTab && uniformSize != null) {
            return new Dimension(uniformSize);
        }
        if (actionSize != null) {
            return new Dimension(actionSize);
        }
        return super.getPreferredSize();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        Color bg;
        if (selected) {
            bg = Theme.BTN_BG_SELECTED;
        } else if (hovered) {
            bg = Theme.BTN_BG_HOVER;
        } else {
            bg = Theme.BTN_BG;
        }

        // Slight inset so the button doesn't feel "puffy" in the nav bar
        int x = 0;
        int y = 0;
        int w = getWidth();
        int h = getHeight();

        g2.setColor(bg);
        g2.fillRoundRect(x, y, w, h, 12, 12);

        // Subtle outline for definition on dark nav
        g2.setColor(new Color(255, 255, 255, selected ? 40 : 26));
        g2.setStroke(new BasicStroke(1f));
        g2.drawRoundRect(x, y, w - 1, h - 1, 12, 12);

        Color textColor = selected ? Theme.BTN_TEXT : Theme.BTN_TEXT_MUTED;
        g2.setColor(textColor);
        g2.setFont(getFont());
        FontMetrics metrics = g2.getFontMetrics();
        String label = getText();
        int textX = (w - metrics.stringWidth(label)) / 2;
        int textY = ((h - metrics.getHeight()) / 2) + metrics.getAscent();
        g2.drawString(label, textX, textY);

        g2.dispose();
    }
}
