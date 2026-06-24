import javax.swing.*;
import java.awt.*;
import java.util.List;

/**
 * Dashboard card showing the current calendar year's performance snapshot.
 */
public class CurrentSeasonPanel extends JPanel {

    private static final int CARD_HEIGHT = 98;
    private static final int CARD_PADDING_TOP = 14;
    private static final int CARD_PADDING_BOTTOM = 16;
    private static final int CARD_PADDING_X = 14;
    private static final int LABEL_VALUE_GAP = 8;
    private static final int VALUE_SUBTITLE_GAP = 8;

    private final Dog dog;

    public CurrentSeasonPanel(Dog dog) {
        this.dog = dog;
        setOpaque(false);
        setLayout(new BorderLayout());
        buildPanel();
    }

    private void buildPanel() {
        removeAll();

        int year = CurrentSeasonService.currentYear();
        List<PerformanceRecord> seasonRecords = CurrentSeasonService.seasonRecords(dog);
        SportType sport = CurrentSeasonService.primarySport(dog, seasonRecords);

        if (seasonRecords.isEmpty()) {
            JLabel empty = new JLabel("<html>" + EmptyStateCopy.NO_SEASON_RECORDS + "</html>");
            empty.setFont(Theme.FONT_UI_13);
            empty.setForeground(Theme.TEXT_SUBTLE);
            add(empty, BorderLayout.CENTER);
            return;
        }

        PerformanceRecord best = CurrentSeasonService.seasonBest(seasonRecords, sport);
        double average = CurrentSeasonService.seasonAverage(seasonRecords, sport);

        JPanel grid = new JPanel(new GridLayout(1, 4, 12, 0));
        grid.setOpaque(false);

        grid.add(createMiniStat("Season Best", CurrentSeasonService.formatSeasonScore(best), sport.getDisplayName()));
        grid.add(createMiniStat("Season Avg", CurrentSeasonService.formatSeasonAverage(average, sport), sport.getDisplayName()));
        grid.add(createMiniStat("Events", String.valueOf(seasonRecords.size()), String.valueOf(year)));
        grid.add(createMiniStat("Progress", shortImprovement(seasonRecords, sport), "First to latest", true));

        add(grid, BorderLayout.CENTER);
    }

    private String shortImprovement(List<PerformanceRecord> seasonRecords, SportType sport) {
        String full = CurrentSeasonService.buildImprovementLabel(seasonRecords, sport);
        if (full.startsWith("Improved")) {
            return full.substring("Improved ".length()).replace(" from first run to latest.", " gain");
        }
        if (full.startsWith("Log another")) {
            return "Need 2+ runs";
        }
        return "Tracking";
    }

    private JPanel createMiniStat(String label, String value, String subtitle) {
        return createMiniStat(label, value, subtitle, false);
    }

    private JPanel createMiniStat(String label, String value, String subtitle, boolean compactValue) {
        JPanel card = new RoundedPanel(18, new Color(248, 250, 255));
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setPreferredSize(new Dimension(10, CARD_HEIGHT));
        card.setMinimumSize(new Dimension(80, CARD_HEIGHT));
        card.setBorder(BorderFactory.createEmptyBorder(
                CARD_PADDING_TOP,
                CARD_PADDING_X,
                CARD_PADDING_BOTTOM,
                CARD_PADDING_X
        ));

        JPanel content = new JPanel();
        content.setOpaque(false);
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel labelView = new JLabel(label.toUpperCase());
        labelView.setFont(new Font("Segoe UI", Font.BOLD, 10));
        labelView.setForeground(Theme.TEXT_SUBTLE);
        labelView.setAlignmentX(Component.LEFT_ALIGNMENT);

        String valueHtml = compactValue
                ? "<html><div style='width:118px;line-height:1.25;'>" + value + "</div></html>"
                : value;
        JLabel valueView = new JLabel(valueHtml);
        valueView.setFont(new Font("Segoe UI", Font.BOLD, compactValue ? 16 : 20));
        valueView.setForeground(Theme.TEXT_DARK);
        valueView.setAlignmentX(Component.LEFT_ALIGNMENT);
        if (compactValue) {
            valueView.setMaximumSize(new Dimension(118, 42));
        }

        JLabel subtitleView = new JLabel(subtitle);
        subtitleView.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        subtitleView.setForeground(new Color(95, 100, 115));
        subtitleView.setAlignmentX(Component.LEFT_ALIGNMENT);

        content.add(labelView);
        content.add(Box.createVerticalStrut(LABEL_VALUE_GAP));
        content.add(valueView);
        content.add(Box.createVerticalStrut(VALUE_SUBTITLE_GAP));
        content.add(subtitleView);

        card.add(Box.createVerticalGlue());
        card.add(content);
        card.add(Box.createVerticalGlue());
        return card;
    }
}
