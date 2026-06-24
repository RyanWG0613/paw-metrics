/*
 * @author Ryan Gordon
 * @version 03/26/2026
 *   This class should:
 *      Show all entries from most recent to last entered
 *      Support search and filtering by sport, season, and event details
 * */

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class HistoryPanel extends JPanel {

    private Dog dog;
    private JPanel recordsListPanel;
    private PawMetricsFrame parentFrame;

    private JComboBox<String> sportFilterBox;
    private JComboBox<String> disciplineFilterBox;
    private JComboBox<String> divisionFilterBox;
    private JComboBox<String> seasonFilterBox;
    private JComboBox<String> sessionFilterBox;
    private JComboBox<String> viewModeBox;
    private JTextField searchField;

    public HistoryPanel(Dog dog, PawMetricsFrame parentFrame) {
        this.dog = dog;
        this.parentFrame = parentFrame;

        setLayout(new BorderLayout(10, 10));
        setBorder(new EmptyBorder(10, 10, 10, 10));

        buildPanel();
    }

    private void buildPanel() {
        String savedSearch = searchField != null ? searchField.getText() : "";
        String savedSport = sportFilterBox != null ? (String) sportFilterBox.getSelectedItem() : RecordFilterUtil.ALL_SPORTS_LABEL;
        String savedDiscipline = disciplineFilterBox != null ? (String) disciplineFilterBox.getSelectedItem() : RecordFilterUtil.ALL_DISCIPLINES_LABEL;
        String savedDivision = divisionFilterBox != null ? (String) divisionFilterBox.getSelectedItem() : RecordFilterUtil.ALL_DIVISIONS_LABEL;
        String savedSeason = seasonFilterBox != null ? (String) seasonFilterBox.getSelectedItem() : RecordFilterUtil.ALL_SEASONS_LABEL;
        String savedSession = sessionFilterBox != null ? (String) sessionFilterBox.getSelectedItem() : RecordFilterUtil.ALL_SESSION_TYPES_LABEL;
        String savedView = viewModeBox != null ? (String) viewModeBox.getSelectedItem() : TrialGroupUtil.ALL_RECORDS_VIEW;

        removeAll();

        JLabel titleLabel = new JLabel("Performance History");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        titleLabel.setForeground(new Color(34, 34, 34));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(2, 2, 8, 0));

        JPanel northPanel = new JPanel(new BorderLayout(0, 10));
        northPanel.setOpaque(false);
        northPanel.add(titleLabel, BorderLayout.NORTH);
        northPanel.add(buildFilterBar(savedSearch, savedSport, savedDiscipline, savedDivision, savedSeason, savedSession, savedView), BorderLayout.CENTER);
        add(northPanel, BorderLayout.NORTH);

        recordsListPanel = new JPanel();
        recordsListPanel.setLayout(new BoxLayout(recordsListPanel, BoxLayout.Y_AXIS));
        recordsListPanel.setOpaque(false);
        updateDockFilterVisibility();
        populateRecordsList();

        JScrollPane scrollPane = new JScrollPane(recordsListPanel);
        scrollPane.setBorder(null);
        scrollPane.getViewport().setOpaque(false);
        scrollPane.setOpaque(false);
        add(scrollPane, BorderLayout.CENTER);

        JButton addRecordButton = new JButton("Add Record");
        JButton editRecordButton = new JButton("Edit Record");
        JButton deleteRecordButton = new JButton("Delete Record");

        addRecordButton.addActionListener(e -> parentFrame.showRecordEntry("History"));
        editRecordButton.addActionListener(e -> {
            parentFrame.setReturnView("History");
            parentFrame.showEditRecordPanel();
        });
        deleteRecordButton.addActionListener(e -> {
            parentFrame.setReturnView("History");
            parentFrame.showDeleteRecordPanel();
        });

        JPanel buttonPanel = new JPanel();
        buttonPanel.setOpaque(false);
        buttonPanel.add(addRecordButton);
        buttonPanel.add(editRecordButton);
        buttonPanel.add(deleteRecordButton);

        add(buttonPanel, BorderLayout.SOUTH);
    }

    private JPanel buildFilterBar(
            String savedSearch,
            String savedSport,
            String savedDiscipline,
            String savedDivision,
            String savedSeason,
            String savedSession,
            String savedView
    ) {
        JPanel filterBar = new RoundedPanel(18, Color.WHITE);
        filterBar.setLayout(new BorderLayout(10, 8));
        filterBar.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));

        JPanel filterGrid = new JPanel(new GridLayout(4, 4, 10, 8));
        filterGrid.setOpaque(false);

        JLabel sportLabel = styledFilterLabel("Sport:");
        sportFilterBox = new JComboBox<>();
        sportFilterBox.addItem(RecordFilterUtil.ALL_SPORTS_LABEL);
        for (SportType sport : SportType.values()) {
            sportFilterBox.addItem(sport.getDisplayName());
        }

        JLabel disciplineLabel = styledFilterLabel("Discipline:");
        disciplineFilterBox = new JComboBox<>();
        disciplineFilterBox.addItem(RecordFilterUtil.ALL_DISCIPLINES_LABEL);
        for (DockDiscipline discipline : DockDiscipline.selectableValues()) {
            disciplineFilterBox.addItem(discipline.getDisplayName());
        }

        JLabel divisionLabel = styledFilterLabel("Division:");
        divisionFilterBox = new JComboBox<>();
        divisionFilterBox.addItem(RecordFilterUtil.ALL_DIVISIONS_LABEL);
        for (DockDivision division : DockDivision.selectableValues()) {
            divisionFilterBox.addItem(division.getDisplayName());
        }

        JLabel seasonLabel = styledFilterLabel("Season:");
        seasonFilterBox = new JComboBox<>();
        seasonFilterBox.addItem(RecordFilterUtil.ALL_SEASONS_LABEL);
        for (Integer year : RecordFilterUtil.getAvailableYears(dog)) {
            seasonFilterBox.addItem(String.valueOf(year));
        }

        JLabel typeLabel = styledFilterLabel("Type:");
        sessionFilterBox = new JComboBox<>();
        sessionFilterBox.addItem(RecordFilterUtil.ALL_SESSION_TYPES_LABEL);
        for (RecordSessionType sessionType : RecordSessionType.values()) {
            sessionFilterBox.addItem(sessionType.getDisplayName());
        }

        JLabel viewLabel = styledFilterLabel("View:");
        viewModeBox = new JComboBox<>();
        viewModeBox.addItem(TrialGroupUtil.ALL_RECORDS_VIEW);
        viewModeBox.addItem(TrialGroupUtil.BY_TRIAL_VIEW);

        JLabel searchLabel = styledFilterLabel("Search:");
        searchField = new JTextField(savedSearch);
        searchField.setToolTipText("Search event, location, notes, date, or session type");

        filterGrid.add(sportLabel);
        filterGrid.add(sportFilterBox);
        filterGrid.add(disciplineLabel);
        filterGrid.add(disciplineFilterBox);
        filterGrid.add(divisionLabel);
        filterGrid.add(divisionFilterBox);
        filterGrid.add(seasonLabel);
        filterGrid.add(seasonFilterBox);
        filterGrid.add(typeLabel);
        filterGrid.add(sessionFilterBox);
        filterGrid.add(viewLabel);
        filterGrid.add(viewModeBox);
        filterGrid.add(searchLabel);
        filterGrid.add(searchField);
        filterGrid.add(new JLabel());
        filterGrid.add(new JLabel());

        sportFilterBox.setSelectedItem(savedSport);
        disciplineFilterBox.setSelectedItem(savedDiscipline);
        divisionFilterBox.setSelectedItem(savedDivision);
        seasonFilterBox.setSelectedItem(savedSeason);
        sessionFilterBox.setSelectedItem(savedSession);
        viewModeBox.setSelectedItem(savedView);

        sportFilterBox.addActionListener(e -> {
            updateDockFilterVisibility();
            populateRecordsList();
        });
        disciplineFilterBox.addActionListener(e -> populateRecordsList());
        divisionFilterBox.addActionListener(e -> populateRecordsList());
        seasonFilterBox.addActionListener(e -> populateRecordsList());
        sessionFilterBox.addActionListener(e -> populateRecordsList());
        viewModeBox.addActionListener(e -> populateRecordsList());
        searchField.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                populateRecordsList();
            }
        });

        filterBar.add(filterGrid, BorderLayout.CENTER);
        return filterBar;
    }

    private void updateDockFilterVisibility() {
        if (disciplineFilterBox == null || divisionFilterBox == null || sportFilterBox == null) {
            return;
        }

        boolean dockSelected = SportType.DOCK_DIVING.getDisplayName().equals(sportFilterBox.getSelectedItem());
        disciplineFilterBox.setEnabled(dockSelected);
        divisionFilterBox.setEnabled(dockSelected);

        if (!dockSelected) {
            if (!RecordFilterUtil.ALL_DISCIPLINES_LABEL.equals(disciplineFilterBox.getSelectedItem())) {
                disciplineFilterBox.setSelectedItem(RecordFilterUtil.ALL_DISCIPLINES_LABEL);
            }
            if (!RecordFilterUtil.ALL_DIVISIONS_LABEL.equals(divisionFilterBox.getSelectedItem())) {
                divisionFilterBox.setSelectedItem(RecordFilterUtil.ALL_DIVISIONS_LABEL);
            }
        }
    }

    private JLabel styledFilterLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(Theme.FONT_UI_13_BOLD);
        label.setForeground(new Color(68, 68, 68));
        return label;
    }

    private void populateRecordsList() {
        if (recordsListPanel == null) {
            return;
        }

        recordsListPanel.removeAll();

        SportType sportFilter = RecordFilterUtil.parseSportFilter((String) sportFilterBox.getSelectedItem());
        DockDiscipline disciplineFilter = RecordFilterUtil.parseDockDisciplineFilter((String) disciplineFilterBox.getSelectedItem());
        DockDivision divisionFilter = RecordFilterUtil.parseDockDivisionFilter((String) divisionFilterBox.getSelectedItem());
        Integer yearFilter = parseYearFilter((String) seasonFilterBox.getSelectedItem());
        RecordSessionType sessionFilter = RecordFilterUtil.parseSessionTypeFilter((String) sessionFilterBox.getSelectedItem());
        String searchText = searchField.getText();
        String viewMode = (String) viewModeBox.getSelectedItem();

        List<PerformanceRecord> records = RecordFilterUtil.filterDogRecords(
                dog,
                sportFilter,
                yearFilter,
                sessionFilter,
                disciplineFilter,
                divisionFilter,
                searchText
        );
        records.sort(Comparator.comparing(PerformanceRecord::getDate).reversed());

        if (records.isEmpty()) {
            JLabel emptyLabel = new JLabel(
                    dog.getRecordCount() == 0
                            ? "No records added yet."
                            : "No records match your filters."
            );
            emptyLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            emptyLabel.setForeground(new Color(95, 95, 95));
            emptyLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
            emptyLabel.setBorder(BorderFactory.createEmptyBorder(6, 4, 0, 0));
            recordsListPanel.add(emptyLabel);
        } else if (TrialGroupUtil.BY_TRIAL_VIEW.equals(viewMode)) {
            populateGroupedRecordsList(records);
        } else {
            for (PerformanceRecord record : records) {
                recordsListPanel.add(createRecordCard(record));
                recordsListPanel.add(Box.createVerticalStrut(14));
            }
        }

        recordsListPanel.revalidate();
        recordsListPanel.repaint();
    }

    private void populateGroupedRecordsList(List<PerformanceRecord> records) {
        TrialGroupUtil.GroupedRecords groupedRecords = TrialGroupUtil.groupByTrial(records);

        for (TrialGroup group : groupedRecords.getGroups()) {
            recordsListPanel.add(createTrialGroupHeader(group));
            recordsListPanel.add(Box.createVerticalStrut(8));

            for (PerformanceRecord record : group.getRecords()) {
                recordsListPanel.add(createRecordCard(record));
                recordsListPanel.add(Box.createVerticalStrut(10));
            }

            recordsListPanel.add(Box.createVerticalStrut(16));
        }

        if (!groupedRecords.getUngrouped().isEmpty()) {
            recordsListPanel.add(createSectionLabel("Other Runs"));
            recordsListPanel.add(Box.createVerticalStrut(8));

            for (PerformanceRecord record : groupedRecords.getUngrouped()) {
                recordsListPanel.add(createRecordCard(record));
                recordsListPanel.add(Box.createVerticalStrut(10));
            }
        }
    }

    private JLabel createSectionLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.BOLD, 15));
        label.setForeground(new Color(70, 70, 70));
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        label.setBorder(BorderFactory.createEmptyBorder(4, 2, 0, 0));
        return label;
    }

    private JPanel createTrialGroupHeader(TrialGroup group) {
        JPanel headerPanel = new RoundedPanel(18, new Color(235, 240, 250));
        headerPanel.setLayout(new BorderLayout(12, 0));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));
        headerPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        headerPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 120));

        JPanel textPanel = new JPanel();
        textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));
        textPanel.setOpaque(false);

        JLabel titleLabel = new JLabel(group.getEventName());
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        titleLabel.setForeground(new Color(40, 40, 40));
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        String locationText = group.getLocation().isBlank() ? "No location set" : group.getLocation();
        JLabel metaLabel = new JLabel(
                locationText + "  •  " + group.getDateRangeLabel() + "  •  " + group.getRecordCount() + " runs"
        );
        metaLabel.setFont(Theme.FONT_UI_13);
        metaLabel.setForeground(new Color(90, 90, 90));
        metaLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        textPanel.add(titleLabel);
        textPanel.add(Box.createVerticalStrut(4));
        textPanel.add(metaLabel);

        PerformanceRecord highlight = group.getHighlightRecord();
        if (highlight != null) {
            String disciplineSuffix = highlight.getSportType() == SportType.DOCK_DIVING
                    ? " • " + highlight.getHistoryDisciplineLabel()
                    : "";
            JLabel bestLabel = new JLabel(
                    "Best: " + highlight.getDisplayScore()
                            + " (" + highlight.getSportType().getDisplayName() + disciplineSuffix + ")"
            );
            bestLabel.setFont(Theme.FONT_UI_13);
            bestLabel.setForeground(new Color(38, 128, 86));
            bestLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
            textPanel.add(Box.createVerticalStrut(4));
            textPanel.add(bestLabel);
        }

        JButton exportButton = new JButton("Export Recap");
        exportButton.addActionListener(e -> TrialRecapExportDialog.show(this, dog, group));

        JButton sheetButton = new JButton("Print Sheet");
        sheetButton.addActionListener(e -> TrialDaySheetExportDialog.show(this, dog, group));

        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actionPanel.setOpaque(false);
        actionPanel.add(sheetButton);
        actionPanel.add(exportButton);

        headerPanel.add(textPanel, BorderLayout.CENTER);
        headerPanel.add(actionPanel, BorderLayout.EAST);
        return headerPanel;
    }

    private JPanel createRecordCard(PerformanceRecord record) {
        JPanel recordPanel = new RoundedPanel(20, Color.WHITE);
        recordPanel.setLayout(new BoxLayout(recordPanel, BoxLayout.Y_AXIS));
        recordPanel.setOpaque(false);
        recordPanel.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        recordPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        recordPanel.add(createSportBadge(record.getSportType().getDisplayName()));
        recordPanel.add(Box.createVerticalStrut(8));

        JLabel scoreLabel = new JLabel(record.getDisplayScore());
        scoreLabel.setFont(new Font("Segoe UI", Font.BOLD, 32));
        scoreLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        scoreLabel.setForeground(new Color(38, 128, 86));

        String sportLine = record.getSportType().getDisplayName();
        if (record.getSportType() == SportType.DOCK_DIVING) {
            sportLine += " \u2022 " + record.getHistoryDisciplineLabel();
        }

        JLabel sportLabel = new JLabel(sportLine);
        sportLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        sportLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        sportLabel.setForeground(new Color(70, 78, 95));

        JLabel dateLabel = new JLabel(record.getDate());
        dateLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        dateLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        dateLabel.setForeground(new Color(110, 110, 110));

        recordPanel.add(scoreLabel);
        recordPanel.add(Box.createVerticalStrut(6));
        recordPanel.add(sportLabel);
        if (record.getSportType() == SportType.DOCK_DIVING) {
            recordPanel.add(Box.createVerticalStrut(4));
            recordPanel.add(createDetailLabel(
                    record.getHistoryDivisionLabel() + " • " + record.getHistorySanctioningLabel()
            ));
        }
        recordPanel.add(Box.createVerticalStrut(5));
        recordPanel.add(dateLabel);
        recordPanel.add(Box.createVerticalStrut(5));
        recordPanel.add(createSessionTypeLabel(record.getSessionType()));

        if (record.getSportType() == SportType.DOCK_DIVING && record.isTitleLegEarned()) {
            recordPanel.add(Box.createVerticalStrut(5));
            recordPanel.add(createDetailLabel("Title leg earned"));
        }

        if (record.getEventName() != null && !record.getEventName().isBlank()) {
            recordPanel.add(Box.createVerticalStrut(5));
            recordPanel.add(createDetailLabel("Event: " + record.getEventName()));
        }

        if (!record.getLocation().isBlank()) {
            recordPanel.add(Box.createVerticalStrut(5));
            recordPanel.add(createDetailLabel("Location: " + record.getLocation()));
        }

        if (record.getNotes() != null && !record.getNotes().isBlank()) {
            recordPanel.add(Box.createVerticalStrut(5));
            recordPanel.add(createDetailLabel("Notes: " + record.getNotes(), true));
        }

        return recordPanel;
    }

    private JLabel createSportBadge(String sportName) {
        JLabel badge = new JLabel(sportName.toUpperCase());
        badge.setFont(new Font("Segoe UI", Font.BOLD, 10));
        badge.setForeground(new Color(43, 103, 246));
        badge.setOpaque(true);
        badge.setBackground(new Color(235, 242, 255));
        badge.setBorder(BorderFactory.createEmptyBorder(3, 8, 3, 8));
        badge.setAlignmentX(Component.LEFT_ALIGNMENT);
        return badge;
    }

    private JLabel createSessionTypeLabel(RecordSessionType sessionType) {
        JLabel label = new JLabel(sessionType.getDisplayName());
        label.setFont(new Font("Segoe UI", Font.BOLD, 12));
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        label.setForeground(sessionType == RecordSessionType.PRACTICE
                ? new Color(74, 108, 168)
                : new Color(36, 125, 78));
        return label;
    }

    private JLabel createDetailLabel(String text) {
        return createDetailLabel(text, false);
    }

    private JLabel createDetailLabel(String text, boolean italic) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", italic ? Font.ITALIC : Font.PLAIN, 13));
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        label.setForeground(new Color(90, 90, 90));
        return label;
    }

    private Integer parseYearFilter(String selected) {
        if (selected == null || selected.equals(RecordFilterUtil.ALL_SEASONS_LABEL)) {
            return null;
        }

        try {
            return Integer.parseInt(selected);
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    public void refreshPanel() {
        buildPanel();
        revalidate();
        repaint();
    }
}
