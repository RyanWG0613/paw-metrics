import javax.swing.*;
import javax.swing.border.Border;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;

/**
 * Dashboard trophy display for up to two user-selected favorite achievements.
 */
public class FavoriteAchievementsPanel extends JPanel {

    private static final String MEDAL_1_PATH = "src/images/medal1.PNG";
    private static final String MEDAL_2_PATH = "src/images/medal2.PNG";
    private static final int MEDAL_SIZE = 88;
    private static final int HOVER_OUTLINE_INSET = 2;
    private static final int TROPHY_ROW_HEIGHT = 182;

    private final Dog dog;
    private final PawMetricsFrame parentFrame;

    public FavoriteAchievementsPanel(Dog dog, PawMetricsFrame parentFrame) {
        this.dog = dog;
        this.parentFrame = parentFrame;

        setOpaque(false);
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
        buildPanel();
    }

    private void buildPanel() {
        removeAll();

        TitleHighlightHelper.FeaturedTitle featuredTitle = TitleHighlightHelper.getFeaturedTitle(dog);
        if (featuredTitle != null) {
            add(createFeaturedTitlePanel(featuredTitle));
            add(Box.createVerticalStrut(10));
        }

        int count = dog.getAchievementCount();
        JLabel summaryLabel = new JLabel(count + " badge" + (count == 1 ? "" : "s") + " earned");
        summaryLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        summaryLabel.setForeground(new Color(45, 50, 65));
        summaryLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        summaryLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 8, 0));
        add(summaryLabel);

        if (count == 0) {
            JLabel emptyLabel = new JLabel(EmptyStateCopy.NO_ACHIEVEMENTS);
            emptyLabel.setFont(Theme.FONT_UI_13);
            emptyLabel.setForeground(new Color(115, 120, 135));
            emptyLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
            add(emptyLabel);
            add(Box.createVerticalStrut(14));
            add(createFutureBadgePlaceholder());
            return;
        }

        add(Box.createVerticalStrut(1));

        JPanel trophyRow = new JPanel(new GridLayout(1, 2, 8, 0));
        trophyRow.setOpaque(false);
        trophyRow.setPreferredSize(new Dimension(0, TROPHY_ROW_HEIGHT));
        trophyRow.setMinimumSize(new Dimension(0, TROPHY_ROW_HEIGHT));
        trophyRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, TROPHY_ROW_HEIGHT));
        trophyRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        trophyRow.add(createTrophySlot(0, MEDAL_1_PATH, false));
        trophyRow.add(createTrophySlot(1, MEDAL_2_PATH, true));

        JLabel hintLabel = new JLabel("Click a trophy to choose which badges show here.");
        hintLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        hintLabel.setForeground(new Color(115, 120, 135));
        hintLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        hintLabel.setBorder(BorderFactory.createEmptyBorder(4, 0, 0, 0));

        add(trophyRow);
        add(hintLabel);
        add(Box.createVerticalStrut(4));
        add(createFutureBadgePlaceholder());
    }

    private JPanel createFeaturedTitlePanel(TitleHighlightHelper.FeaturedTitle featuredTitle) {
        boolean earned = featuredTitle.isEarned();
        FeaturedTitleHighlightCard panel = new FeaturedTitleHighlightCard(
                24,
                earned ? new Color(255, 249, 236) : new Color(246, 248, 252),
                earned
        );
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 18, 15, 18));
        panel.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 104));

        JLabel eyebrow = new JLabel(earned ? "FEATURED TITLE" : "TITLE IN PROGRESS");
        eyebrow.setFont(new Font("Segoe UI", Font.PLAIN, 9));
        eyebrow.setForeground(earned ? new Color(158, 128, 58) : Theme.TEXT_SUBTLE);
        eyebrow.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel title = new JLabel(featuredTitle.getTitleName());
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));
        title.setForeground(new Color(32, 36, 48));
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel subtitle = new JLabel(
                featuredTitle.getDisciplineName() + "  \u2022  " + featuredTitle.getSubtitle()
        );
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        subtitle.setForeground(Theme.TEXT_SUBTLE);
        subtitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        panel.add(eyebrow);
        panel.add(Box.createVerticalStrut(7));
        panel.add(title);
        panel.add(Box.createVerticalStrut(5));
        panel.add(subtitle);
        return panel;
    }

    /**
     * Premium award-style highlight card with a soft warm surface and no form-like border.
     */
    private static final class FeaturedTitleHighlightCard extends RoundedPanel {
        private final boolean earned;

        FeaturedTitleHighlightCard(int cornerRadius, Color fillColor, boolean earned) {
            super(cornerRadius, fillColor);
            this.earned = earned;
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);

            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int inset = 2;
            int x = inset + 10;
            int y = inset + 6;
            int width = Math.max(0, getWidth() - (inset * 2) - 20);
            int barHeight = earned ? 5 : 4;

            Color accentStart = earned ? new Color(228, 188, 72) : new Color(180, 190, 210);
            Color accentEnd = earned ? new Color(200, 160, 48) : new Color(150, 165, 190);
            g2.setPaint(new GradientPaint(x, y, accentStart, x + width, y, accentEnd));
            g2.fillRoundRect(x, y, width, barHeight, 4, 4);

            g2.dispose();
        }
    }

    private JPanel createFutureBadgePlaceholder() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createDashedBorder(new Color(210, 214, 225), 1f, 6f, 6f, false),
                BorderFactory.createEmptyBorder(6, 10, 6, 10)
        ));
        panel.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 26));

        JLabel label = new JLabel("More badges and titles will appear here as you progress.");
        label.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        label.setForeground(new Color(130, 136, 150));
        panel.add(label, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createTrophySlot(int slot, String medalPath, boolean showDivider) {
        Achievement favorite = dog.getFavoriteAchievement(slot);

        RoundedPanel trophyCard = new RoundedPanel(18, new Color(252, 253, 255));
        trophyCard.setLayout(new BorderLayout(0, 6));
        trophyCard.setBorder(BorderFactory.createEmptyBorder(10, 8, 12, 8));
        trophyCard.setOpaque(false);

        JPanel imagePanel = createHoverOutlineContainer();
        if (favorite != null) {
            AchievementType type = favorite.getType();
            if (type != null) {
                ImageIcon medalIcon = loadMedalIcon(medalPath, MEDAL_SIZE);
                if (medalIcon != null) {
                    imagePanel.add(new JLabel(medalIcon));
                } else {
                    imagePanel.add(createFallbackTrophy(type));
                }
            } else {
                imagePanel.add(createFallbackTrophyLabel(favorite));
            }
            wireFilledSlot(imagePanel, slot);
        } else {
            imagePanel.add(createEmptySlotButton(slot));
        }

        JLabel titleLabel = new JLabel("<html><div style='text-align:center;'>"
                + (favorite != null ? favorite.getTitle() : "Add favorite") + "</div></html>");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 11));
        titleLabel.setForeground(favorite != null ? new Color(45, 50, 65) : new Color(150, 155, 168));
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);

        if (favorite != null) {
            wireFilledSlot(titleLabel, slot, false);
            wireFilledSlot(trophyCard, slot, false);
        }

        JPanel textBlock = new JPanel();
        textBlock.setOpaque(false);
        textBlock.setLayout(new BoxLayout(textBlock, BoxLayout.Y_AXIS));
        textBlock.add(titleLabel);
        if (favorite == null) {
            JLabel descLabel = new JLabel("Choose a badge");
            descLabel.setFont(new Font("Segoe UI", Font.PLAIN, 10));
            descLabel.setForeground(new Color(130, 136, 150));
            descLabel.setHorizontalAlignment(SwingConstants.CENTER);
            textBlock.add(Box.createVerticalStrut(2));
            textBlock.add(descLabel);
        }

        trophyCard.add(imagePanel, BorderLayout.NORTH);
        trophyCard.add(textBlock, BorderLayout.SOUTH);

        JPanel slotPanel = new JPanel(new BorderLayout());
        slotPanel.setOpaque(false);
        slotPanel.setBorder(slotBorder(showDivider));
        slotPanel.add(trophyCard, BorderLayout.NORTH);
        return slotPanel;
    }

    private JPanel createHoverOutlineContainer() {
        JPanel imagePanel = new JPanel(new GridBagLayout());
        imagePanel.setOpaque(false);
        imagePanel.setBorder(BorderFactory.createEmptyBorder(
                HOVER_OUTLINE_INSET,
                HOVER_OUTLINE_INSET,
                HOVER_OUTLINE_INSET,
                HOVER_OUTLINE_INSET
        ));
        return imagePanel;
    }

    private Border slotBorder(boolean showDivider) {
        Border padding = BorderFactory.createEmptyBorder(0, 4, 2, 4);
        if (!showDivider) {
            return padding;
        }
        return BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 1, 0, 0, new Color(225, 228, 235)),
                padding
        );
    }

    private JPanel createEmptySlotButton(int slot) {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setPreferredSize(new Dimension(MEDAL_SIZE, MEDAL_SIZE));
        panel.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        JLabel plusLabel = new JLabel("＋", SwingConstants.CENTER);
        plusLabel.setFont(new Font("Segoe UI", Font.PLAIN, 28));

        Color normalPlus = new Color(180, 186, 198);
        Color hoverPlus = new Color(43, 103, 246);
        Color normalBorder = new Color(210, 214, 222);
        Color hoverBorder = new Color(120, 160, 255);
        Color normalBg = new Color(248, 249, 252);
        Color hoverBg = new Color(235, 242, 255);

        plusLabel.setForeground(normalPlus);
        panel.setOpaque(true);
        panel.setBackground(normalBg);
        applyEmptySlotStyle(panel, plusLabel, normalBorder, normalBg, normalPlus);

        panel.add(plusLabel);

        MouseAdapter hoverClickListener = new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                applyEmptySlotStyle(panel, plusLabel, hoverBorder, hoverBg, hoverPlus);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                applyEmptySlotStyle(panel, plusLabel, normalBorder, normalBg, normalPlus);
            }

            @Override
            public void mouseClicked(MouseEvent e) {
                showFavoritePickerForSlot(slot);
            }
        };

        panel.addMouseListener(hoverClickListener);
        plusLabel.addMouseListener(hoverClickListener);

        return panel;
    }

    private void wireFilledSlot(JComponent component, int slot) {
        wireFilledSlot(component, slot, true);
    }

    private void wireFilledSlot(JComponent component, int slot, boolean reserveOutlineSpace) {
        component.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        component.setToolTipText("Click to change displayed achievement");

        Color hoverBorder = new Color(43, 103, 246, 80);
        Border restingBorder = reserveOutlineSpace
                ? BorderFactory.createEmptyBorder(
                        HOVER_OUTLINE_INSET,
                        HOVER_OUTLINE_INSET,
                        HOVER_OUTLINE_INSET,
                        HOVER_OUTLINE_INSET
                )
                : BorderFactory.createEmptyBorder(0, 0, 0, 0);

        MouseAdapter listener = new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                component.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(hoverBorder, 2, true),
                        BorderFactory.createEmptyBorder(0, 0, 0, 0)
                ));
            }

            @Override
            public void mouseExited(MouseEvent e) {
                component.setBorder(restingBorder);
            }

            @Override
            public void mouseClicked(MouseEvent e) {
                showFavoritePickerForSlot(slot);
            }
        };

        component.addMouseListener(listener);
        component.setBorder(restingBorder);
    }

    private void applyEmptySlotStyle(
            JPanel panel,
            JLabel plusLabel,
            Color borderColor,
            Color background,
            Color plusColor
    ) {
        panel.setBackground(background);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(borderColor, 1, true),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));
        plusLabel.setForeground(plusColor);
        panel.repaint();
    }

    private JLabel createFallbackTrophy(AchievementType type) {
        Color accent = AchievementBadgePanel.tierColor(type.getTier());
        JLabel label = new JLabel("★", SwingConstants.CENTER);
        label.setFont(new Font("Segoe UI", Font.BOLD, 36));
        label.setForeground(accent);
        label.setPreferredSize(new Dimension(MEDAL_SIZE, MEDAL_SIZE));
        return label;
    }

    private JLabel createFallbackTrophyLabel(Achievement achievement) {
        AchievementType type = achievement.getType();
        if (type != null) {
            return createFallbackTrophy(type);
        }

        JLabel label = new JLabel("★", SwingConstants.CENTER);
        label.setFont(new Font("Segoe UI", Font.BOLD, 36));
        label.setForeground(Theme.ACCENT);
        label.setPreferredSize(new Dimension(MEDAL_SIZE, MEDAL_SIZE));
        return label;
    }

    private ImageIcon loadMedalIcon(String path, int size) {
        java.io.File file = new java.io.File(path);
        if (!file.exists()) {
            return null;
        }

        ImageIcon icon = new ImageIcon(path);
        if (icon.getIconWidth() <= 0) {
            return null;
        }

        Image scaled = icon.getImage().getScaledInstance(size, size, Image.SCALE_SMOOTH);
        return new ImageIcon(scaled);
    }

    private void showFavoritePickerForSlot(int slot) {
        ArrayList<Achievement> earned = dog.getListOfAchievements();
        if (earned.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Earn at least one badge before choosing a favorite.");
            return;
        }

        DefaultListModel<AchievementOption> model = new DefaultListModel<>();
        model.addElement(AchievementOption.none());

        for (Achievement achievement : earned) {
            model.addElement(AchievementOption.from(achievement));
        }

        JList<AchievementOption> list = new JList<>(model);
        list.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        list.setCellRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(
                    JList<?> list,
                    Object value,
                    int index,
                    boolean isSelected,
                    boolean cellHasFocus
            ) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof AchievementOption option) {
                    setText(option.getDisplayText());
                }
                return this;
            }
        });

        Achievement current = dog.getFavoriteAchievement(slot);
        if (current != null) {
            for (int i = 0; i < model.size(); i++) {
                AchievementOption option = model.getElementAt(i);
                if (option.matches(current)) {
                    list.setSelectedIndex(i);
                    break;
                }
            }
        } else {
            list.setSelectedIndex(0);
        }

        JScrollPane scrollPane = new JScrollPane(list);
        scrollPane.setPreferredSize(new Dimension(340, 190));

        JPanel form = new JPanel(new BorderLayout(0, 10));
        form.add(new JLabel("Choose a badge to display in this dashboard slot:"), BorderLayout.NORTH);
        form.add(scrollPane, BorderLayout.CENTER);

        int result = JOptionPane.showConfirmDialog(
                this,
                form,
                "Dashboard Achievement",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );

        if (result != JOptionPane.OK_OPTION) {
            return;
        }

        AchievementOption selected = list.getSelectedValue();
        if (selected == null || selected.isNone()) {
            dog.setFavoriteAtSlot(slot, null);
        } else {
            dog.setFavoriteAtSlot(slot, selected.getAchievementId());
        }

        new DataManager().saveDogs(parentFrame.getDogs());
        refreshPanel();
    }

    private static final class AchievementOption {
        private final String achievementId;
        private final String title;
        private final String dateEarned;

        private AchievementOption(String achievementId, String title, String dateEarned) {
            this.achievementId = achievementId;
            this.title = title;
            this.dateEarned = dateEarned;
        }

        static AchievementOption none() {
            return new AchievementOption(null, "None", null);
        }

        static AchievementOption from(Achievement achievement) {
            String id = achievement.getAchievementId();
            if (id == null || id.isBlank()) {
                AchievementType type = achievement.getType();
                id = type != null ? type.getId() : achievement.getTitle();
            }
            return new AchievementOption(id, achievement.getTitle(), achievement.getDateEarned());
        }

        boolean isNone() {
            return achievementId == null;
        }

        String getAchievementId() {
            return achievementId;
        }

        String getDisplayText() {
            if (isNone()) {
                return "None — leave this slot empty";
            }
            return title + "  •  Earned " + dateEarned;
        }

        boolean matches(Achievement achievement) {
            if (achievement == null) {
                return false;
            }
            if (achievementId != null && achievementId.equals(achievement.getAchievementId())) {
                return true;
            }
            AchievementType type = achievement.getType();
            return type != null && achievementId != null && achievementId.equals(type.getId());
        }
    }

    public void refreshPanel() {
        buildPanel();
        revalidate();
        repaint();
    }
}
