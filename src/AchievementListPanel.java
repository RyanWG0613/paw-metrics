import javax.swing.*;
import java.awt.*;
import java.util.List;

/**
 * Scrollable achievement list with unlocked badges first, then in-progress badges.
 */
public class AchievementListPanel extends JPanel {

    private final Dog dog;
    private final AchievementProgressService progressService = new AchievementProgressService();

    private JComboBox<String> sportFilterBox;
    private String selectedSportLabel = RecordFilterUtil.ALL_SPORTS_LABEL;
    private JPanel listPanel;
    private JScrollPane scrollPane;
    private JPanel filterBarPanel;

    public AchievementListPanel(Dog dog) {
        this.dog = dog;
        setOpaque(false);
        setLayout(new BorderLayout());
        setMinimumSize(new Dimension(0, 180));
        buildPanel();
    }

    public JPanel getFilterBarPanel() {
        return filterBarPanel;
    }

    private void buildPanel() {
        removeAll();

        filterBarPanel = buildFilterBar();

        listPanel = new JPanel();
        listPanel.setOpaque(false);
        listPanel.setLayout(new BoxLayout(listPanel, BoxLayout.Y_AXIS));

        scrollPane = new JScrollPane(listPanel);
        scrollPane.setBorder(null);
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);
        scrollPane.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPane.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED);
        scrollPane.setWheelScrollingEnabled(true);
        scrollPane.setPreferredSize(new Dimension(0, 0));
        scrollPane.setMinimumSize(new Dimension(0, 180));

        add(scrollPane, BorderLayout.CENTER);
        scrollPane.getViewport().addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override
            public void componentResized(java.awt.event.ComponentEvent e) {
                updateScrollContentSize();
            }
        });
        populateAchievementList();
    }

    private JPanel buildFilterBar() {
        JPanel filterBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        filterBar.setOpaque(false);

        JLabel sportLabel = new JLabel("Sport:");
        sportLabel.setFont(Theme.FONT_UI_13_BOLD);
        sportLabel.setForeground(Theme.TEXT_SUBTLE);

        sportFilterBox = new JComboBox<>();
        sportFilterBox.addItem(RecordFilterUtil.ALL_SPORTS_LABEL);
        for (SportType sport : AchievementCatalog.getSportsWithAchievements()) {
            sportFilterBox.addItem(sport.getDisplayName());
        }
        sportFilterBox.setSelectedItem(selectedSportLabel);
        sportFilterBox.addActionListener(e -> {
            selectedSportLabel = (String) sportFilterBox.getSelectedItem();
            populateAchievementList();
        });

        filterBar.add(sportLabel);
        filterBar.add(sportFilterBox);
        return filterBar;
    }

    private void populateAchievementList() {
        listPanel.removeAll();

        SportType sportFilter = RecordFilterUtil.parseSportFilter(selectedSportLabel);
        List<AchievementDisplayItem> items = progressService.getProfileAchievementsSorted(dog, sportFilter);

        if (items.isEmpty()) {
            listPanel.add(createEmptyLabel(buildEmptyMessage(sportFilter)));
        } else {
            boolean hasEarned = items.stream().anyMatch(AchievementDisplayItem::isEarned);
            boolean showMotivation = !hasEarned
                    && items.stream().noneMatch(item ->
                    item.getProgress() != null && item.getProgress().getPercent() > 0);

            if (showMotivation) {
                listPanel.add(createEmptyLabel(buildEmptyMessage(sportFilter)));
            }

            boolean dividerAdded = false;
            for (AchievementDisplayItem item : items) {
                if (!dividerAdded && hasEarned && !item.isEarned()) {
                    listPanel.add(createSectionLabel("Still Working Toward"));
                    listPanel.add(Box.createVerticalStrut(6));
                    dividerAdded = true;
                }

                AchievementBadgePanel badge = new AchievementBadgePanel(
                        item.getType(),
                        item.isEarned(),
                        item.getEarnedAchievement(),
                        item.isEarned() ? null : item.getProgress()
                );
                badge.setAlignmentX(Component.LEFT_ALIGNMENT);
                listPanel.add(badge);
                listPanel.add(Box.createVerticalStrut(8));
            }
        }

        listPanel.revalidate();
        listPanel.repaint();
        updateScrollContentSize();
    }

    private void updateScrollContentSize() {
        if (scrollPane == null || listPanel == null) {
            return;
        }

        int width = Math.max(scrollPane.getViewport().getWidth(), 1);
        int height = 0;
        for (Component component : listPanel.getComponents()) {
            height += component.getPreferredSize().height;
        }

        listPanel.setPreferredSize(new Dimension(width, height));
        listPanel.revalidate();
        scrollPane.revalidate();
        scrollPane.repaint();
    }

    @Override
    public Dimension getMaximumSize() {
        return new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE);
    }

    private String buildEmptyMessage(SportType sportFilter) {
        if (sportFilter == null) {
            return "Keep training to earn your first badge.";
        }
        return "No " + sportFilter.getDisplayName() + " achievements to show yet.";
    }

    private JLabel createSectionLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(Theme.FONT_UI_13_BOLD);
        label.setForeground(Theme.TEXT_SUBTLE);
        label.setBorder(BorderFactory.createEmptyBorder(6, 2, 0, 0));
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        return label;
    }

    private JLabel createEmptyLabel(String message) {
        JLabel emptyLabel = new JLabel(message);
        emptyLabel.setFont(Theme.FONT_UI_13);
        emptyLabel.setForeground(new Color(110, 115, 130));
        emptyLabel.setBorder(BorderFactory.createEmptyBorder(4, 2, 10, 0));
        emptyLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        return emptyLabel;
    }

    public void refreshPanel() {
        if (sportFilterBox != null) {
            selectedSportLabel = (String) sportFilterBox.getSelectedItem();
        }
        populateAchievementList();
        revalidate();
        repaint();
    }
}
