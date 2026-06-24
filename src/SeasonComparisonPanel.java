import javax.swing.*;
import java.awt.*;

/**
 * Dashboard panel comparing the selected season to the prior year.
 */
public class SeasonComparisonPanel extends JPanel {

    private final Dog dog;
    private final SeasonComparisonService comparisonService = new SeasonComparisonService();

    private SportType sportFilter;
    private Integer seasonYear;

    public SeasonComparisonPanel(Dog dog) {
        this.dog = dog;
        setOpaque(false);
        setLayout(new BorderLayout());
        refresh(null, null);
    }

    public void refresh(SportType sportFilter, Integer seasonYear) {
        this.sportFilter = sportFilter;
        this.seasonYear = seasonYear;
        removeAll();

        SeasonComparisonResult result = comparisonService.compare(dog, sportFilter, seasonYear);
        if (result == null) {
            add(createMessageLabel("Log a few runs to see season-over-season progress."), BorderLayout.CENTER);
            revalidate();
            repaint();
            return;
        }

        JPanel cards = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        cards.setOpaque(false);

        cards.add(createComparisonCard(
                "Records",
                String.valueOf(result.getCurrentRecordCount()),
                formatCountDelta(result),
                result.getRecordCountDelta() >= 0
        ));

        if (sportFilter != null) {
            cards.add(createComparisonCard(
                    "Best",
                    formatBest(result.getCurrentBest()),
                    formatBestDelta(result),
                    result.getBestDelta() != null && result.getBestDelta() >= 0
            ));
            cards.add(createComparisonCard(
                    "Average",
                    formatAverage(result.getCurrentAverage()),
                    formatAverageDelta(result),
                    result.getAverageDelta() != null && result.getAverageDelta() >= 0
            ));
        }

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        JLabel title = new JLabel(result.getCurrentYear() + " vs " + result.getPreviousYear());
        title.setFont(new Font("Segoe UI", Font.BOLD, 14));
        title.setForeground(Theme.TEXT_DARK);

        JLabel scope = new JLabel(result.getScopeLabel());
        scope.setFont(Theme.FONT_UI_13);
        scope.setForeground(Theme.TEXT_SUBTLE);

        header.add(title, BorderLayout.NORTH);
        header.add(scope, BorderLayout.SOUTH);

        if (!result.hasPreviousSeasonData()) {
            cards.add(createMessageLabel("No " + result.getPreviousYear() + " data yet — keep logging to compare next year."));
        }

        add(header, BorderLayout.NORTH);
        add(cards, BorderLayout.CENTER);

        revalidate();
        repaint();
    }

    private JPanel createComparisonCard(String label, String value, String deltaText, boolean positive) {
        JPanel card = new RoundedPanel(18, new Color(248, 250, 255));
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));
        card.setPreferredSize(new Dimension(150, 110));

        JLabel labelComponent = new JLabel(label);
        labelComponent.setFont(Theme.FONT_UI_13_BOLD);
        labelComponent.setForeground(Theme.TEXT_SUBTLE);
        labelComponent.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel valueComponent = new JLabel(value);
        valueComponent.setFont(new Font("Segoe UI", Font.BOLD, 24));
        valueComponent.setForeground(Theme.TEXT_DARK);
        valueComponent.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel deltaComponent = new JLabel(deltaText);
        deltaComponent.setFont(Theme.FONT_UI_13);
        deltaComponent.setForeground(positive ? new Color(36, 125, 78) : new Color(180, 90, 70));
        deltaComponent.setAlignmentX(Component.LEFT_ALIGNMENT);

        card.add(labelComponent);
        card.add(Box.createVerticalStrut(6));
        card.add(valueComponent);
        card.add(Box.createVerticalStrut(4));
        card.add(deltaComponent);

        return card;
    }

    private JLabel createMessageLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(Theme.FONT_UI_13);
        label.setForeground(Theme.TEXT_SUBTLE);
        label.setBorder(BorderFactory.createEmptyBorder(8, 0, 0, 0));
        return label;
    }

    private String formatCountDelta(SeasonComparisonResult result) {
        if (!result.hasPreviousSeasonData()) {
            return "First season tracked";
        }
        int delta = result.getRecordCountDelta();
        if (delta == 0) {
            return "Same as " + result.getPreviousYear();
        }
        return (delta > 0 ? "+" : "") + delta + " vs " + result.getPreviousYear();
    }

    private String formatBest(PerformanceRecord record) {
        if (record == null) {
            return "--";
        }
        return formatNumber(record.getScore()) + " " + record.getUnit();
    }

    private String formatBestDelta(SeasonComparisonResult result) {
        if (!result.hasPreviousSeasonData()) {
            return "No prior best yet";
        }
        Double delta = result.getBestDelta();
        if (delta == null) {
            return "Select a sport to compare";
        }
        if (delta == 0) {
            return "Same as " + result.getPreviousYear();
        }
        String unit = result.getCurrentBest() != null ? result.getCurrentBest().getUnit() : "";
        return (delta > 0 ? "+" : "") + formatNumber(delta) + " " + unit;
    }

    private String formatAverage(double value) {
        if (value == 0) {
            return "--";
        }
        return formatNumber(value);
    }

    private String formatAverageDelta(SeasonComparisonResult result) {
        if (!result.hasPreviousSeasonData()) {
            return "No prior average yet";
        }
        Double delta = result.getAverageDelta();
        if (delta == null) {
            return "Not enough data";
        }
        if (delta == 0) {
            return "Same as " + result.getPreviousYear();
        }
        return (delta > 0 ? "+" : "") + formatNumber(delta);
    }

    private String formatNumber(double value) {
        if (value == (long) value) {
            return String.valueOf((long) value);
        }
        return String.format("%.1f", value);
    }
}
