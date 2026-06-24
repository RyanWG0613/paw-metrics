/*
 * @author Ryan Gordon
 * @version 03/24/2026
 *   This class should:
 *      Hold the actual content of the screen
 *      Hold all the sections you see in the UI
 *      The information on the Dashboard should tell the user:
 *          "How is my dog doing right now?"
 *          "What progress have we made?"
 *          "What should I do next?"
 * */

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class DashboardPanel extends JPanel {

    private JPanel headerPanel;
    private JPanel recordsPanel;
    private JPanel achievementsPanel;

    private Dog dog;
    private PawMetricsFrame parentFrame;

    private Integer selectedSeasonYear = null;
    private SportType selectedSportFilter = null;
    private DockDiscipline selectedDockDisciplineFilter = DockDiscipline.DISTANCE;
    private JPanel overviewStatsContent;
    private PerformanceGraphPanel performanceGraphPanel;
    private JComboBox<String> sportComboBox;
    private JComboBox<String> disciplineComboBox;
    private JComboBox<String> seasonComboBox;

    public DashboardPanel(Dog dog, PawMetricsFrame parentFrame) {
        this.dog = dog;
        this.parentFrame = parentFrame;

        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(
                PremiumDogHeaderPanel.PAGE_CONTENT_INSETS.top,
                PremiumDogHeaderPanel.PAGE_CONTENT_INSETS.left,
                PremiumDogHeaderPanel.PAGE_CONTENT_INSETS.bottom,
                PremiumDogHeaderPanel.PAGE_CONTENT_INSETS.right
        ));
        setBackground(new Color(245, 247, 250));

        buildPanel();
    }

    private void buildHeaderPanel() {
        headerPanel = PremiumDogHeaderPanel.buildWithPhotoPicker(
                dog,
                this,
                () -> {
                    new DataManager().saveDogs(parentFrame.getDogs());
                    parentFrame.refreshAfterRecordSaved();
                },
                () -> {
                    new DataManager().saveDogs(parentFrame.getDogs());
                    parentFrame.refreshAfterDogUpdated();
                }
        );
    }

    private void buildMainContent() {
        recordsPanel = new JPanel(new BorderLayout(0, 16));
        recordsPanel.setOpaque(false);

        overviewStatsContent = new JPanel(new BorderLayout());
        overviewStatsContent.setOpaque(false);

        JPanel awardsPanel = createSectionPanel("Awards & Titles");
        Container awardsCenter = (Container) awardsPanel.getComponent(1);
        awardsCenter.removeAll();
        awardsCenter.setLayout(new BorderLayout());
        awardsCenter.add(new FavoriteAchievementsPanel(dog, parentFrame), BorderLayout.CENTER);
        awardsPanel.setPreferredSize(new Dimension(270, 310));
        awardsPanel.setMinimumSize(new Dimension(240, 280));

        buildHeaderPanel();

        JPanel identityColumn = new JPanel(new BorderLayout(0, 8));
        identityColumn.setOpaque(false);
        identityColumn.setPreferredSize(new Dimension(440, 10));
        identityColumn.add(headerPanel, BorderLayout.NORTH);
        identityColumn.add(new AtAGlancePanel(dog), BorderLayout.CENTER);

        JPanel overviewWrapper = new JPanel(new BorderLayout());
        overviewWrapper.setOpaque(false);
        overviewWrapper.setBorder(BorderFactory.createEmptyBorder(4, 4, 14, 8));
        overviewWrapper.add(overviewStatsContent, BorderLayout.NORTH);

        JPanel topRowPanel = new JPanel(new BorderLayout(18, 0));
        topRowPanel.setOpaque(false);
        topRowPanel.add(identityColumn, BorderLayout.WEST);
        topRowPanel.add(overviewWrapper, BorderLayout.CENTER);
        topRowPanel.add(awardsPanel, BorderLayout.EAST);

        JPanel currentSeasonPanel = createSectionPanel("Current Season (" + CurrentSeasonService.currentYear() + ")");
        Container seasonCenter = (Container) currentSeasonPanel.getComponent(1);
        seasonCenter.removeAll();
        seasonCenter.setLayout(new BorderLayout());
        seasonCenter.add(new CurrentSeasonPanel(dog), BorderLayout.CENTER);
        currentSeasonPanel.setPreferredSize(new Dimension(10, 132));
        currentSeasonPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 140));

        JPanel graphPanel = createSectionPanel("Performance Over Time");

        // Build graph area: a small sport filter + the reusable graph renderer
        JPanel graphCenter = (JPanel) graphPanel.getComponent(1);
        graphCenter.removeAll();
        graphCenter.setLayout(new BorderLayout(6, 4));
        graphCenter.setOpaque(false);

        JPanel graphToolbar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        graphToolbar.setOpaque(false);

        JLabel sportLabel = new JLabel("Sport:");
        sportLabel.setFont(Theme.FONT_UI_13_BOLD);
        sportLabel.setForeground(new Color(70, 78, 95));

        if (selectedSportFilter == null) {
            selectedSportFilter = RecordFilterUtil.getSportWithMostRecords(dog);
        }

        sportComboBox = new JComboBox<>();
        for (SportType s : SportType.values()) {
            sportComboBox.addItem(s.getDisplayName());
        }
        sportComboBox.setSelectedItem(selectedSportFilter.getDisplayName());

        sportComboBox.setFont(Theme.FONT_UI_13);
        sportComboBox.setPreferredSize(new Dimension(140, 30));

        JLabel seasonLabel = new JLabel("Season:");
        seasonLabel.setFont(Theme.FONT_UI_13_BOLD);
        seasonLabel.setForeground(new Color(70, 78, 95));

        seasonComboBox = new JComboBox<>();
        seasonComboBox.addItem(RecordFilterUtil.ALL_SEASONS_LABEL);
        for (Integer year : RecordFilterUtil.getAvailableYears(dog)) {
            seasonComboBox.addItem(String.valueOf(year));
        }
        if (selectedSeasonYear != null) {
            seasonComboBox.setSelectedItem(String.valueOf(selectedSeasonYear));
        }
        seasonComboBox.setFont(Theme.FONT_UI_13);
        seasonComboBox.setPreferredSize(new Dimension(100, 30));

        JLabel disciplineLabel = new JLabel("Discipline:");
        disciplineLabel.setFont(Theme.FONT_UI_13_BOLD);
        disciplineLabel.setForeground(new Color(70, 78, 95));

        disciplineComboBox = new JComboBox<>();
        for (DockDiscipline discipline : DockDiscipline.selectableValues()) {
            disciplineComboBox.addItem(discipline.getDisplayName());
        }
        if (selectedDockDisciplineFilter == null) {
            selectedDockDisciplineFilter = DockDiscipline.DISTANCE;
        }
        disciplineComboBox.setSelectedItem(selectedDockDisciplineFilter.getDisplayName());
        disciplineComboBox.setFont(Theme.FONT_UI_13);
        disciplineComboBox.setPreferredSize(new Dimension(140, 30));

        performanceGraphPanel = new PerformanceGraphPanel(dog);
        performanceGraphPanel.setMinimumSize(new Dimension(360, 280));
        performanceGraphPanel.setPreferredSize(new Dimension(640, 360));
        performanceGraphPanel.setSeasonFilter(selectedSeasonYear);

        sportComboBox.addActionListener(e -> updateDashboardFilters());
        seasonComboBox.addActionListener(e -> updateDashboardFilters());
        disciplineComboBox.addActionListener(e -> updateDashboardFilters());

        graphToolbar.add(sportLabel);
        graphToolbar.add(sportComboBox);
        graphToolbar.add(disciplineLabel);
        graphToolbar.add(disciplineComboBox);
        graphToolbar.add(seasonLabel);
        graphToolbar.add(seasonComboBox);

        updateDisciplineFilterVisibility();

        graphCenter.add(graphToolbar, BorderLayout.NORTH);
        graphCenter.add(performanceGraphPanel, BorderLayout.CENTER);

        updateDashboardFilters();

        JPanel goalsPanel = createSectionPanel("Goals");

        Container goalsCenter = (Container) goalsPanel.getComponent(1);
        goalsCenter.removeAll();
        goalsCenter.setLayout(new BorderLayout());
        GoalsPanel goalsContent = new GoalsPanel(dog, parentFrame);
        goalsCenter.add(goalsContent, BorderLayout.CENTER);
        goalsPanel.setPreferredSize(new Dimension(260, 430));

        graphPanel.setMinimumSize(new Dimension(420, 320));

        JPanel leftMainPanel = new JPanel(new BorderLayout(0, 14));
        leftMainPanel.setOpaque(false);
        leftMainPanel.add(currentSeasonPanel, BorderLayout.NORTH);
        leftMainPanel.add(graphPanel, BorderLayout.CENTER);

        JPanel rightPanel = new JPanel(new BorderLayout());
        rightPanel.setOpaque(false);
        rightPanel.setPreferredSize(new Dimension(270, 10));
        goalsPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        rightPanel.add(goalsPanel, BorderLayout.CENTER);

        JPanel mainRowPanel = new JPanel(new BorderLayout(20, 0));
        mainRowPanel.setOpaque(false);
        mainRowPanel.add(leftMainPanel, BorderLayout.CENTER);
        mainRowPanel.add(rightPanel, BorderLayout.EAST);

        recordsPanel.add(topRowPanel, BorderLayout.NORTH);
        recordsPanel.add(mainRowPanel, BorderLayout.CENTER);
    }

    private void updateDashboardFilters() {
        selectedSportFilter = RecordFilterUtil.parseSportFilter((String) sportComboBox.getSelectedItem());
        selectedSeasonYear = parseSeasonSelection((String) seasonComboBox.getSelectedItem());

        updateDisciplineFilterVisibility();

        if (selectedSportFilter == SportType.DOCK_DIVING) {
            selectedDockDisciplineFilter = RecordFilterUtil.parseDockDisciplineFilter((String) disciplineComboBox.getSelectedItem());
            if (selectedDockDisciplineFilter == null) {
                selectedDockDisciplineFilter = DockDiscipline.DISTANCE;
                disciplineComboBox.setSelectedItem(DockDiscipline.DISTANCE.getDisplayName());
            }
        }

        performanceGraphPanel.setSportFilter(selectedSportFilter);
        performanceGraphPanel.setSeasonFilter(selectedSeasonYear);
        performanceGraphPanel.setDockDisciplineFilter(
                selectedSportFilter == SportType.DOCK_DIVING ? selectedDockDisciplineFilter : null
        );
        populateOverviewStats(overviewStatsContent, selectedSeasonYear, selectedSportFilter, selectedDockDisciplineFilter);
    }

    private void updateDisciplineFilterVisibility() {
        if (disciplineComboBox == null || sportComboBox == null) {
            return;
        }

        boolean dockSelected = SportType.DOCK_DIVING.getDisplayName().equals(sportComboBox.getSelectedItem());
        disciplineComboBox.setEnabled(dockSelected);
    }

    private void populateOverviewStats(
            JPanel container,
            Integer seasonYear,
            SportType sportFilter,
            DockDiscipline dockDisciplineFilter
    ) {
        container.removeAll();

        List<PerformanceRecord> records = RecordFilterUtil.filterDogRecords(dog, null, seasonYear, null);
        StatsCalculator statsCalculator = new StatsCalculator();

        SportType statsSport = sportFilter != null ? sportFilter : RecordFilterUtil.getSportWithMostRecords(dog);
        PerformanceRecord bestRecord;
        double avg;
        String avgUnit;
        if (statsSport == SportType.DOCK_DIVING) {
            DockDiscipline discipline = dockDisciplineFilter != null ? dockDisciplineFilter : DockDiscipline.DISTANCE;
            List<PerformanceRecord> dockRecords = DockStatsService.getRecords(dog, discipline).stream()
                    .filter(record -> seasonYear == null || RecordFilterUtil.extractYear(record.getDate()) == seasonYear)
                    .toList();
            bestRecord = statsCalculator.getBestRecord(dockRecords, statsSport);
            avg = statsCalculator.getAverageScore(dockRecords, statsSport);
            avgUnit = discipline.getUnit();
        } else {
            bestRecord = statsCalculator.getBestRecord(records, statsSport);
            avg = statsCalculator.getAverageScore(records, statsSport);
            avgUnit = statsSport.getUnit();
        }

        String bestText = bestRecord == null ? "--" : formatOverviewScore(bestRecord);
        String avgText = avg == 0 ? "--" : formatOverviewAverage(avg, avgUnit, statsSport, dockDisciplineFilter);

        int totalRecords = statsCalculator.getTotalRecords(records);
        String bestLabel = statsSport.getDisplayName().toUpperCase() + "<br>BEST";
        String avgLabel = statsSport.getDisplayName().toUpperCase() + "<br>AVG";

        JPanel overviewColumn = new JPanel();
        overviewColumn.setOpaque(false);
        overviewColumn.setLayout(new BoxLayout(overviewColumn, BoxLayout.Y_AXIS));

        String featuredSubtitle = statsSport.getDisplayName() + " Best";
        if (statsSport == SportType.DOCK_DIVING && dockDisciplineFilter != null) {
            featuredSubtitle = dockDisciplineFilter.getDisplayName() + "  \u2022  " + statsSport.getDisplayName();
        }
        overviewColumn.add(FeaturedAccomplishmentCard.build("Personal Best", bestText, featuredSubtitle));
        overviewColumn.add(Box.createVerticalStrut(10));

        JPanel statsRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        statsRow.setOpaque(false);
        statsRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        statsRow.add(createStatCard(String.valueOf(totalRecords), seasonYear == null ? "TOTAL<br>RECORDS" : "SEASON<br>RECORDS", new Color(232, 240, 252), new Color(50, 120, 210)));
        statsRow.add(createStatCard(String.valueOf(dog.getAchievementCount()), "TITLES<br>EARNED", new Color(255, 248, 220), new Color(220, 170, 30)));
        statsRow.add(createStatCard(avgText, avgLabel, new Color(245, 240, 250), new Color(150, 100, 200)));
        overviewColumn.add(statsRow);

        container.setLayout(new BorderLayout());
        container.add(overviewColumn, BorderLayout.CENTER);

        if (totalRecords == 0) {
            JLabel emptyState = new JLabel(EmptyStateCopy.NO_RECORDS_YET);
            emptyState.setFont(new Font("Segoe UI", Font.PLAIN, 11));
            emptyState.setForeground(new Color(110, 110, 110));
            emptyState.setBorder(BorderFactory.createEmptyBorder(6, 0, 0, 0));
            container.add(emptyState, BorderLayout.SOUTH);
        }

        container.revalidate();
        container.repaint();
    }

    private String formatOverviewScore(PerformanceRecord record) {
        if (record.getSportType() == SportType.DOCK_DIVING) {
            return DockScoreFormatter.formatRecordScore(record);
        }
        return DockScoreFormatter.formatPlainScore(record.getScore(), record.getUnit());
    }

    private String formatOverviewAverage(
            double avg,
            String unit,
            SportType sport,
            DockDiscipline dockDisciplineFilter
    ) {
        if (sport == SportType.DOCK_DIVING) {
            DockDiscipline discipline = dockDisciplineFilter != null ? dockDisciplineFilter : DockDiscipline.DISTANCE;
            if (discipline == DockDiscipline.HYDRO_DASH) {
                return DockScoreFormatter.formatPlainScore(avg, unit);
            }
            return DockScoreFormatter.formatFeetInches(avg);
        }
        return DockScoreFormatter.formatPlainScore(avg, unit);
    }

    private Integer parseSeasonSelection(String selected) {
        if (selected == null || selected.equals(RecordFilterUtil.ALL_SEASONS_LABEL)) {
            return null;
        }

        try {
            return Integer.parseInt(selected);
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    private JPanel createSectionPanel(String title) {
        JPanel panel = new RoundedPanel(26, Color.WHITE);
        panel.setLayout(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        titleLabel.setForeground(new Color(40, 40, 40));

        panel.add(titleLabel, BorderLayout.NORTH);
        JPanel contentWrapper = new JPanel(new BorderLayout());
        contentWrapper.setOpaque(false);
        contentWrapper.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));

        panel.add(contentWrapper, BorderLayout.CENTER);

        return panel;
    }

    private void buildPanel() {
        setBackground(new Color(245, 247, 250));
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(
                PremiumDogHeaderPanel.PAGE_CONTENT_INSETS.top,
                PremiumDogHeaderPanel.PAGE_CONTENT_INSETS.left,
                PremiumDogHeaderPanel.PAGE_CONTENT_INSETS.bottom,
                PremiumDogHeaderPanel.PAGE_CONTENT_INSETS.right
        ));

        buildMainContent();

        add(recordsPanel, BorderLayout.CENTER);
    }

    public void refreshPanel() {
        removeAll();
        buildPanel();
        revalidate();
        repaint();
    }

    private JPanel createHeroStatCard(String value, String label, Color bgColor, Color accentColor) {
        StatCardPanel card = new StatCardPanel(bgColor, accentColor, true);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setPreferredSize(new Dimension(148, 196));
        card.setMinimumSize(new Dimension(132, 184));
        card.setBorder(BorderFactory.createEmptyBorder(18, 14, 30, 14));

        JLabel valueLabel = new JLabel(value);
        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 26));
        valueLabel.setForeground(accentColor);
        valueLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        valueLabel.setHorizontalAlignment(SwingConstants.CENTER);

        JLabel textLabel = new JLabel("<html><div style='text-align:center;'>" + label + "</div></html>");
        textLabel.setFont(new Font("Segoe UI", Font.BOLD, 11));
        textLabel.setForeground(new Color(55, 55, 55));
        textLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        textLabel.setHorizontalAlignment(SwingConstants.CENTER);

        card.add(Box.createVerticalGlue());
        card.add(valueLabel);
        card.add(Box.createVerticalStrut(8));
        card.add(textLabel);
        card.add(Box.createVerticalGlue());
        return card;
    }

    private JPanel createStatCard(String value, String label, Color bgColor, Color accentColor) {
        StatCardPanel card = new StatCardPanel(bgColor, accentColor);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setPreferredSize(new Dimension(108, 188));
        card.setMinimumSize(new Dimension(96, 176));
        card.setBorder(BorderFactory.createEmptyBorder(16, 12, 28, 12));

        JLabel valueLabel = new JLabel(value);
        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 19));
        valueLabel.setForeground(accentColor);
        valueLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        valueLabel.setHorizontalAlignment(SwingConstants.CENTER);

        JLabel textLabel = new JLabel("<html><div style='text-align:center;'>" + label + "</div></html>");
        textLabel.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        textLabel.setForeground(new Color(55, 55, 55));
        textLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        textLabel.setHorizontalAlignment(SwingConstants.CENTER);

        card.add(Box.createVerticalGlue());
        card.add(valueLabel);
        card.add(Box.createVerticalStrut(8));
        card.add(textLabel);
        card.add(Box.createVerticalGlue());

        return card;
    }

    private JPanel createCardPanel() {
        JPanel panel = new JPanel();
        panel.setBackground(Color.WHITE);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 220, 220)),
                BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));

        return panel;
    }
}
