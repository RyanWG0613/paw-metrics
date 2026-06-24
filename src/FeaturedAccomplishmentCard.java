import javax.swing.*;
import java.awt.*;

/**
 * Large dashboard highlight for the dog's most impressive current stat.
 */
public final class FeaturedAccomplishmentCard {

    private FeaturedAccomplishmentCard() {}

    public static JPanel build(String eyebrow, String value, String subtitle) {
        Color accent = new Color(60, 160, 60);
        RoundedPanel card = new RoundedPanel(24, new Color(232, 245, 232));
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.setMaximumSize(new Dimension(280, 130));

        JLabel eyebrowLabel = new JLabel(eyebrow.toUpperCase());
        eyebrowLabel.setFont(new Font("Segoe UI", Font.BOLD, 11));
        eyebrowLabel.setForeground(new Color(70, 130, 70));
        eyebrowLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel valueLabel = new JLabel(value);
        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 36));
        valueLabel.setForeground(accent);
        valueLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel subtitleLabel = new JLabel(subtitle);
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        subtitleLabel.setForeground(Theme.TEXT_SUBTLE);
        subtitleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        card.add(eyebrowLabel);
        card.add(Box.createVerticalStrut(6));
        card.add(valueLabel);
        card.add(Box.createVerticalStrut(4));
        card.add(subtitleLabel);
        return card;
    }
}
