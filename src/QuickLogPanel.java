import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * Compact dashboard form for logging a run in fewer steps.
 */
public class QuickLogPanel extends JPanel {

    private final Dog dog;
    private final PawMetricsFrame parentFrame;

    private JComboBox<SportType> sportBox;
    private JComboBox<DockDiscipline> dockDisciplineBox;
    private JComboBox<DockDivision> dockDivisionBox;
    private SanctioningBodyFieldPanel sanctioningFieldPanel;
    private JCheckBox titleLegBox;
    private JPanel dockFieldsPanel;
    private JTextField scoreField;
    private JComboBox<RecordSessionType> sessionTypeBox;
    private JTextField eventField;
    private Runnable onSuccess;

    public QuickLogPanel(Dog dog, PawMetricsFrame parentFrame) {
        this.dog = dog;
        this.parentFrame = parentFrame;

        setOpaque(false);
        setLayout(new BorderLayout(0, 10));
        buildPanel();
    }

    public void setOnSuccess(Runnable onSuccess) {
        this.onSuccess = onSuccess;
    }

    private void buildPanel() {
        removeAll();

        PerformanceRecord recentDock = findMostRecentDockRecord();

        JPanel topRow = new JPanel(new GridLayout(1, 5, 10, 8));
        topRow.setOpaque(false);

        sportBox = new JComboBox<>(SportType.values());
        sportBox.setSelectedItem(guessDefaultSport());

        dockDisciplineBox = new JComboBox<>(DockDiscipline.selectableValues());
        dockDisciplineBox.setSelectedItem(guessDefaultDiscipline(recentDock));

        scoreField = new JTextField();
        sessionTypeBox = new JComboBox<>(RecordSessionType.values());
        sessionTypeBox.setSelectedItem(RecordSessionType.COMPETITION);

        eventField = new JTextField();
        eventField.setText(guessDefaultEventName());

        topRow.add(labeledField("Sport", sportBox));
        topRow.add(labeledField("Discipline", dockDisciplineBox));
        topRow.add(labeledField("Score", scoreField));
        topRow.add(labeledField("Type", sessionTypeBox));
        topRow.add(labeledField("Event / Trial", eventField));

        dockDivisionBox = new JComboBox<>(DockDivision.selectableValues());
        DockFormDefaults.selectDivision(
                dockDivisionBox,
                DockFormDefaults.defaultDivision(dog, recentDock)
        );

        sanctioningFieldPanel = new SanctioningBodyFieldPanel(dog);
        sanctioningFieldPanel.setOnChange(this::updateTitleLegCheckboxText);
        sanctioningFieldPanel.applyDefaultName(
                DockFormDefaults.defaultSanctioningName(dog, recentDock)
        );

        titleLegBox = new JCheckBox(buildTitleLegCheckboxText());

        dockFieldsPanel = new JPanel(new GridLayout(2, 2, 10, 0));
        dockFieldsPanel.setOpaque(false);
        dockFieldsPanel.add(labeledField("Division", dockDivisionBox));
        dockFieldsPanel.add(labeledField("Sanctioning", sanctioningFieldPanel));
        dockFieldsPanel.add(labeledField("Title Progress", titleLegBox));
        dockFieldsPanel.add(new JLabel());

        sportBox.addActionListener(e -> updateDockFieldVisibility());
        sessionTypeBox.addActionListener(e -> {
            updateDefaultSanctioning();
            updateDockFieldVisibility();
        });
        updateDockFieldVisibility();

        JButton logButton = new JButton("Log Run");
        logButton.setFont(new Font("Segoe UI", Font.BOLD, 13));
        logButton.addActionListener(e -> saveQuickRecord());

        JPanel buttonRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        buttonRow.setOpaque(false);
        buttonRow.add(logButton);

        JPanel formPanel = new JPanel();
        formPanel.setOpaque(false);
        formPanel.setLayout(new BoxLayout(formPanel, BoxLayout.Y_AXIS));
        formPanel.add(topRow);
        formPanel.add(Box.createVerticalStrut(8));
        formPanel.add(dockFieldsPanel);

        add(formPanel, BorderLayout.CENTER);
        add(buttonRow, BorderLayout.SOUTH);
    }

    private JPanel labeledField(String label, JComponent field) {
        JPanel panel = new JPanel(new BorderLayout(0, 4));
        panel.setOpaque(false);

        JLabel title = new JLabel(label);
        title.setFont(Theme.FONT_UI_13_BOLD);
        title.setForeground(Theme.TEXT_SUBTLE);

        panel.add(title, BorderLayout.NORTH);
        panel.add(field, BorderLayout.CENTER);
        return panel;
    }

    private SportType guessDefaultSport() {
        PerformanceRecord recent = findMostRecentRecord();
        return recent != null ? recent.getSportType() : SportType.DOCK_DIVING;
    }

    private DockDiscipline guessDefaultDiscipline(PerformanceRecord recentDock) {
        if (recentDock == null) {
            return DockDiscipline.DISTANCE;
        }
        DockDiscipline stored = recentDock.getDockDiscipline();
        return stored != null && stored != DockDiscipline.UNSPECIFIED
                ? stored
                : recentDock.getEffectiveDockDiscipline();
    }

    private String guessDefaultEventName() {
        PerformanceRecord recent = findMostRecentRecord();
        if (recent == null || recent.getEventName() == null || recent.getEventName().isBlank()) {
            return "";
        }
        return recent.getEventName();
    }

    private PerformanceRecord findMostRecentRecord() {
        PerformanceRecord mostRecent = null;
        for (PerformanceRecord record : dog.getListOfRecords()) {
            if (mostRecent == null || record.getDate().compareTo(mostRecent.getDate()) > 0) {
                mostRecent = record;
            }
        }
        return mostRecent;
    }

    private PerformanceRecord findMostRecentDockRecord() {
        PerformanceRecord mostRecent = null;
        for (PerformanceRecord record : dog.getListOfRecords()) {
            if (record.getSportType() != SportType.DOCK_DIVING) {
                continue;
            }
            if (mostRecent == null || record.getDate().compareTo(mostRecent.getDate()) > 0) {
                mostRecent = record;
            }
        }
        return mostRecent;
    }

    private void saveQuickRecord() {
        try {
            SportType sportType = (SportType) sportBox.getSelectedItem();
            double score = Double.parseDouble(scoreField.getText().trim());
            RecordSessionType sessionType = (RecordSessionType) sessionTypeBox.getSelectedItem();
            String eventName = eventField.getText().trim();
            String date = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE);

            DockDiscipline dockDiscipline = null;
            DockDivision dockDivision = null;
            String sanctioningBodyName = "";
            boolean titleLegEarned = false;
            if (sportType == SportType.DOCK_DIVING) {
                dockDiscipline = (DockDiscipline) dockDisciplineBox.getSelectedItem();
                dockDivision = (DockDivision) dockDivisionBox.getSelectedItem();
                if (!sanctioningFieldPanel.validateForSave(this)) {
                    return;
                }
                sanctioningBodyName = sanctioningFieldPanel.getSanctioningBodyNameForSave();
                titleLegEarned = titleLegBox.isSelected();
            }

            PerformanceRecord recent = findMostRecentRecord();
            String location = recent != null ? recent.getLocation() : "";

            PerformanceRecord record = new PerformanceRecord(
                    date,
                    sportType,
                    score,
                    eventName,
                    location,
                    "",
                    sessionType,
                    dockDiscipline,
                    dockDivision,
                    sanctioningBodyName,
                    titleLegEarned
            );

            RecordSaveService.SaveResult result = new RecordSaveService()
                    .saveRecord(dog, record, parentFrame.getDogs());

            if (result.isPersonalBest() || !result.getNewUnlocks().isEmpty()) {
                CelebrationDialog.show(this, dog, result.isPersonalBest(), record, result.getNewUnlocks());
            } else {
                JOptionPane.showMessageDialog(this, "Run logged successfully.");
            }

            scoreField.setText("");
            if (onSuccess != null) {
                onSuccess.run();
            } else {
                parentFrame.refreshAfterRecordSaved();
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Please enter a valid score.");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Could not log run: " + ex.getMessage());
        }
    }

    private void updateDockFieldVisibility() {
        boolean dockSelected = sportBox.getSelectedItem() == SportType.DOCK_DIVING;
        dockFieldsPanel.setVisible(dockSelected);
        Component disciplineWrapper = dockDisciplineBox.getParent();
        if (disciplineWrapper != null) {
            disciplineWrapper.setVisible(dockSelected);
        }

        boolean showTitleLeg = dockSelected && sessionTypeBox.getSelectedItem() == RecordSessionType.COMPETITION;
        titleLegBox.setVisible(showTitleLeg);
        if (!showTitleLeg) {
            titleLegBox.setSelected(false);
        }
    }

    private String buildTitleLegCheckboxText() {
        return "Counts toward " + sanctioningFieldPanel.getCurrentSanctioningBodyLabel() + " title";
    }

    private void updateTitleLegCheckboxText() {
        titleLegBox.setText(buildTitleLegCheckboxText());
    }

    private void updateDefaultSanctioning() {
        if (sportBox.getSelectedItem() != SportType.DOCK_DIVING) {
            return;
        }
        applyDefaultSanctioning();
    }

    private void applyDefaultSanctioning() {
        sanctioningFieldPanel.refreshOptions();
        sanctioningFieldPanel.applyDefaultName(
                DockFormDefaults.defaultSanctioningName(dog, findMostRecentDockRecord())
        );
        updateTitleLegCheckboxText();
    }

    public void refreshPanel() {
        buildPanel();
        revalidate();
        repaint();
    }
}
