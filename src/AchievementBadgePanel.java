import javax.swing.*;
import java.awt.*;

/**
 * One achievement badge card with optional progress bar for locked badges.
 */
public class AchievementBadgePanel extends JPanel {

    private final AchievementType type;
    private final boolean earned;
    private final Achievement earnedAchievement;
    private final AchievementProgress progress;

    public AchievementBadgePanel(AchievementType type, boolean earned, Achievement earnedAchievement) {
        this(type, earned, earnedAchievement, null);
    }

    public AchievementBadgePanel(
            AchievementType type,
            boolean earned,
            Achievement earnedAchievement,
            AchievementProgress progress
    ) {
        this.type = type;
        this.earned = earned;
        this.earnedAchievement = earnedAchievement;
        this.progress = progress;

        setOpaque(false);
        setLayout(new BorderLayout(10, 0));
        setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
        if (earned) {
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 78));
        }

        Color accent = tierColor(type.getTier());
        JPanel card = new RoundedPanel(16, earned ? Color.WHITE : new Color(248, 249, 252));
        card.setLayout(new BorderLayout(12, 0));
        card.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));

        JPanel iconPanel = new JPanel(new GridBagLayout());
        iconPanel.setOpaque(false);
        iconPanel.setPreferredSize(new Dimension(42, 42));

        JLabel iconLabel = new JLabel(earned ? "★" : "○");
        iconLabel.setFont(new Font("Segoe UI", Font.BOLD, earned ? 22 : 18));
        iconLabel.setForeground(earned ? accent : new Color(180, 186, 198));
        iconPanel.add(iconLabel);

        JPanel textPanel = new JPanel();
        textPanel.setOpaque(false);
        textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));

        JLabel titleLabel = new JLabel(type.getTitle());
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        titleLabel.setForeground(earned ? new Color(30, 34, 45) : new Color(120, 126, 140));

        JLabel descLabel = new JLabel(type.getDescription());
        descLabel.setFont(Theme.FONT_UI_13);
        descLabel.setForeground(new Color(105, 110, 125));

        textPanel.add(titleLabel);
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        textPanel.add(Box.createVerticalStrut(3));
        textPanel.add(descLabel);
        descLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        if (earned && earnedAchievement != null) {
            JLabel dateLabel = new JLabel("Earned " + earnedAchievement.getDateEarned());
            dateLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
            dateLabel.setForeground(accent);
            dateLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
            textPanel.add(Box.createVerticalStrut(4));
            textPanel.add(dateLabel);
        } else if (progress != null) {
            ProgressBarPanel progressBar = new ProgressBarPanel(progress.getPercent(), accent);
            progressBar.setPreferredSize(new Dimension(10, 8));
            progressBar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 8));
            progressBar.setAlignmentX(Component.LEFT_ALIGNMENT);

            JLabel progressLabel = createWrappedProgressLabel(progress.getProgressLabel());
            progressLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

            JPanel progressSection = new JPanel(new BorderLayout(0, 5));
            progressSection.setOpaque(false);
            progressSection.setAlignmentX(Component.LEFT_ALIGNMENT);
            progressSection.add(progressBar, BorderLayout.NORTH);
            progressSection.add(progressLabel, BorderLayout.CENTER);

            textPanel.add(Box.createVerticalStrut(6));
            textPanel.add(progressSection);
        } else {
            JLabel lockedLabel = new JLabel("Locked");
            lockedLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
            lockedLabel.setForeground(new Color(170, 176, 188));
            lockedLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
            textPanel.add(Box.createVerticalStrut(4));
            textPanel.add(lockedLabel);
        }

        card.add(iconPanel, BorderLayout.WEST);
        card.add(textPanel, BorderLayout.CENTER);

        if (earned) {
            JPanel accentBar = new JPanel();
            accentBar.setBackground(accent);
            accentBar.setPreferredSize(new Dimension(4, 0));
            card.add(accentBar, BorderLayout.EAST);
        }

        add(card, BorderLayout.CENTER);
    }

    private static JLabel createWrappedProgressLabel(String text) {
        String safeText = escapeHtml(text);
        JLabel label = new JLabel(
                "<html><div style='width:260px;color:rgb(55,60,72);font-family:Segoe UI;font-size:12pt;'>"
                        + safeText
                        + "</div></html>"
        );
        label.setBorder(BorderFactory.createEmptyBorder(0, 1, 0, 0));
        return label;
    }

    private static String escapeHtml(String text) {
        if (text == null) {
            return "";
        }
        return text.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;");
    }

    public static Color tierColor(BadgeTier tier) {
        return switch (tier) {
            case BRONZE -> new Color(180, 120, 45);
            case SILVER -> new Color(130, 140, 155);
            case GOLD -> new Color(210, 165, 35);
            case ELITE -> new Color(43, 103, 246);
        };
    }
}
