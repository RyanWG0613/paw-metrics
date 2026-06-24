/*
 * @author Ryan Gordon
 * @version 03/26/2026
 *   This class should:
 *      Allow users to add enter records from the user standpoint
 *      Allow users to click "Save" to save their entries
 * */

import javax.swing.*;
import java.awt.*;

public class RecordEntryPanel extends JPanel {

    private Dog dog;
    private PawMetricsFrame parentFrame;
    private PerformanceRecord editingRecord;

    private JLabel titleLabel;
    private JButton saveButton;

    private JComboBox<SportType> sportTypeJComboBox;
    private JComboBox<DockDiscipline> dockDisciplineBox;
    private JComboBox<DockDivision> dockDivisionBox;
    private SanctioningBodyFieldPanel sanctioningFieldPanel;
    private JLabel dockDisciplineLabel;
    private JLabel dockDivisionLabel;
    private JLabel sanctioningLabel;
    private JCheckBox titleLegBox;
    private JLabel titleLegLabel;
    private JTextField dateField;
    private JLabel scoreLabel;
    private JTextField scoreField;
    private JTextField eventNameField;
    private JTextField locationField;
    private JComboBox<RecordSessionType> sessionTypeBox;
    private JTextArea notesArea;

    public RecordEntryPanel(Dog dog, PawMetricsFrame parentFrame) {
        this.dog = dog;
        this.parentFrame = parentFrame;

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        setOpaque(false);

        buildPanel();
    }

    private void buildPanel() {
        titleLabel = new JLabel("Add Performance Record");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        titleLabel.setForeground(new Color(34, 34, 34));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(2, 2, 8, 0));
        add(titleLabel, BorderLayout.NORTH);

        JPanel formCard = new RoundedPanel(24, Color.WHITE);
        formCard.setLayout(new BorderLayout());
        formCard.setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));

        JPanel formPanel = new JPanel(new GridLayout(13, 2, 10, 10));
        formPanel.setOpaque(false);

        JLabel dateLabel = new JLabel("Date:");
        dateField = new JTextField();

        JLabel sportTypeLabel = new JLabel("Sport Type:");
        sportTypeJComboBox = new JComboBox<>(SportType.values());

        dockDisciplineLabel = new JLabel("Discipline:");
        dockDisciplineBox = new JComboBox<>(DockDiscipline.selectableValues());
        dockDisciplineBox.setSelectedItem(DockDiscipline.DISTANCE);

        dockDivisionLabel = new JLabel("Division:");
        dockDivisionBox = new JComboBox<>(DockDivision.selectableValues());
        DockFormDefaults.selectDivision(dockDivisionBox, DockFormDefaults.defaultDivision(dog));

        sanctioningLabel = new JLabel("Sanctioning Body:");
        sanctioningFieldPanel = new SanctioningBodyFieldPanel(dog);
        sanctioningFieldPanel.setOnChange(this::updateTitleLegCheckboxText);

        titleLegLabel = new JLabel("Title Progress:");
        titleLegBox = new JCheckBox(buildTitleLegCheckboxText());

        scoreLabel = new JLabel("Score:");
        scoreField = new JTextField();

        JLabel eventNameLabel = new JLabel("Event / Trial:");
        eventNameField = new JTextField();

        JLabel locationLabel = new JLabel("Location:");
        locationField = new JTextField();

        JLabel sessionTypeLabel = new JLabel("Session Type:");
        sessionTypeBox = new JComboBox<>(RecordSessionType.values());
        sessionTypeBox.setSelectedItem(RecordSessionType.COMPETITION);

        JLabel notesLabel = new JLabel("Notes:");
        notesArea = new JTextArea(5, 20);
        notesArea.setLineWrap(true);
        notesArea.setWrapStyleWord(true);
        JScrollPane notesScrollPane = new JScrollPane(notesArea);
        notesScrollPane.setBorder(BorderFactory.createLineBorder(new Color(215, 215, 215), 1));

        JLabel[] labels = {
                dateLabel, sportTypeLabel, dockDisciplineLabel, dockDivisionLabel, sanctioningLabel, titleLegLabel,
                scoreLabel, eventNameLabel, locationLabel, sessionTypeLabel, notesLabel
        };
        for (JLabel label : labels) {
            label.setFont(new Font("Segoe UI", Font.BOLD, 13));
            label.setForeground(new Color(68, 68, 68));
        }

        formPanel.add(dateLabel);
        formPanel.add(dateField);
        formPanel.add(sportTypeLabel);
        formPanel.add(sportTypeJComboBox);
        formPanel.add(dockDisciplineLabel);
        formPanel.add(dockDisciplineBox);
        formPanel.add(dockDivisionLabel);
        formPanel.add(dockDivisionBox);
        formPanel.add(sanctioningLabel);
        formPanel.add(sanctioningFieldPanel);
        formPanel.add(titleLegLabel);
        formPanel.add(titleLegBox);
        formPanel.add(scoreLabel);
        formPanel.add(scoreField);
        formPanel.add(eventNameLabel);
        formPanel.add(eventNameField);
        formPanel.add(locationLabel);
        formPanel.add(locationField);
        formPanel.add(sessionTypeLabel);
        formPanel.add(sessionTypeBox);
        formPanel.add(notesLabel);
        formPanel.add(notesScrollPane);

        sportTypeJComboBox.addActionListener(e -> updateDockFieldVisibility());
        dockDisciplineBox.addActionListener(e -> updateScoreLabel());
        sessionTypeBox.addActionListener(e -> {
            updateDefaultSanctioning();
            updateDockFieldVisibility();
        });
        updateDockFieldVisibility();
        applyDefaultSanctioning();

        formCard.add(formPanel, BorderLayout.CENTER);
        add(formCard, BorderLayout.CENTER);

        saveButton = new JButton("Save Record");
        saveButton.addActionListener(e -> saveRecord());

        JButton backButton = new JButton("Back");
        backButton.addActionListener(e -> {
            prepareAddMode();
            parentFrame.returnToPreviousView();
        });

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttonPanel.setOpaque(false);
        buttonPanel.add(backButton);
        buttonPanel.add(saveButton);

        add(buttonPanel, BorderLayout.SOUTH);
    }

    public void prepareAddMode() {
        editingRecord = null;
        titleLabel.setText("Add Performance Record");
        saveButton.setText("Save Record");
        clearFields();
    }

    public void prepareEditMode(PerformanceRecord record) {
        if (record == null) {
            prepareAddMode();
            return;
        }

        editingRecord = record;
        titleLabel.setText("Edit Performance Record");
        saveButton.setText("Save Changes");
        populateFields(record);
    }

    private void populateFields(PerformanceRecord record) {
        dateField.setText(record.getDate() != null ? record.getDate() : "");
        sportTypeJComboBox.setSelectedItem(record.getSportType());
        scoreField.setText(formatScoreForField(record.getScore()));
        eventNameField.setText(record.getEventName() != null ? record.getEventName() : "");
        locationField.setText(record.getLocation());
        notesArea.setText(record.getNotes() != null ? record.getNotes() : "");
        sessionTypeBox.setSelectedItem(record.getSessionType());

        if (record.getSportType() == SportType.DOCK_DIVING) {
            DockDiscipline discipline = record.getDockDiscipline();
            if (discipline == null || discipline == DockDiscipline.UNSPECIFIED) {
                discipline = DockDiscipline.DISTANCE;
            }
            dockDisciplineBox.setSelectedItem(discipline);

            DockDivision division = record.getDockDivision();
            if (division != null && division != DockDivision.UNSPECIFIED) {
                dockDivisionBox.setSelectedItem(division);
            } else {
                DockFormDefaults.selectDivision(dockDivisionBox, DockFormDefaults.defaultDivision(dog));
            }

            sanctioningFieldPanel.refreshOptions();
            sanctioningFieldPanel.setSanctioningBodyName(record.getSanctioningBodyName());

            titleLegBox.setSelected(record.isTitleLegEarned());
        }

        updateDockFieldVisibility();
    }

    private static String formatScoreForField(double score) {
        if (score == (long) score) {
            return String.valueOf((long) score);
        }
        return String.valueOf(score);
    }

    private void saveRecord() {
        try {
            String date = dateField.getText().trim();
            SportType sportType = (SportType) sportTypeJComboBox.getSelectedItem();
            double score = Double.parseDouble(scoreField.getText().trim());
            String eventName = eventNameField.getText().trim();
            String location = locationField.getText().trim();
            String notes = notesArea.getText().trim();
            RecordSessionType sessionType = (RecordSessionType) sessionTypeBox.getSelectedItem();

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

            if (editingRecord != null) {
                new RecordSaveService().updateRecord(
                        dog,
                        editingRecord,
                        date,
                        sportType,
                        score,
                        eventName,
                        location,
                        notes,
                        sessionType,
                        dockDiscipline,
                        dockDivision,
                        sanctioningBodyName,
                        titleLegEarned,
                        parentFrame.getDogs()
                );

                JOptionPane.showMessageDialog(this, "Record updated successfully.");
                prepareAddMode();
                parentFrame.refreshAfterRecordSaved();
                parentFrame.returnToPreviousView();
                return;
            }

            PerformanceRecord newRecord = new PerformanceRecord(
                    date,
                    sportType,
                    score,
                    eventName,
                    location,
                    notes,
                    sessionType,
                    dockDiscipline,
                    dockDivision,
                    sanctioningBodyName,
                    titleLegEarned
            );

            RecordSaveService.SaveResult result = new RecordSaveService()
                    .saveRecord(dog, newRecord, parentFrame.getDogs());

            if (result.isPersonalBest() || !result.getNewUnlocks().isEmpty()) {
                CelebrationDialog.show(this, dog, result.isPersonalBest(), newRecord, result.getNewUnlocks());
            } else {
                JOptionPane.showMessageDialog(this, "Record saved successfully.");
            }

            clearFields();
            parentFrame.returnToPreviousView();

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Please enter a valid number for score.");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error saving record: " + ex.getMessage());
        }
    }

    private void clearFields() {
        dateField.setText("");
        scoreField.setText("");
        eventNameField.setText("");
        locationField.setText("");
        notesArea.setText("");
        sportTypeJComboBox.setSelectedIndex(0);
        sessionTypeBox.setSelectedItem(RecordSessionType.COMPETITION);
        dockDisciplineBox.setSelectedItem(DockDiscipline.DISTANCE);
        DockFormDefaults.selectDivision(dockDivisionBox, DockFormDefaults.defaultDivision(dog));
        applyDefaultSanctioning();
        titleLegBox.setSelected(false);
        updateDockFieldVisibility();
    }

    private void updateDockFieldVisibility() {
        boolean dockSelected = sportTypeJComboBox.getSelectedItem() == SportType.DOCK_DIVING;
        dockDisciplineLabel.setVisible(dockSelected);
        dockDisciplineBox.setVisible(dockSelected);
        dockDivisionLabel.setVisible(dockSelected);
        dockDivisionBox.setVisible(dockSelected);
        sanctioningLabel.setVisible(dockSelected);
        sanctioningFieldPanel.setVisible(dockSelected);

        boolean showTitleLeg = dockSelected && sessionTypeBox.getSelectedItem() == RecordSessionType.COMPETITION;
        titleLegLabel.setVisible(showTitleLeg);
        titleLegBox.setVisible(showTitleLeg);
        if (!showTitleLeg) {
            titleLegBox.setSelected(false);
        }

        updateScoreLabel();
        updateTitleLegCheckboxText();
    }

    private String buildTitleLegCheckboxText() {
        return "Counts toward " + sanctioningFieldPanel.getCurrentSanctioningBodyLabel() + " title";
    }

    private void updateTitleLegCheckboxText() {
        titleLegBox.setText(buildTitleLegCheckboxText());
    }

    private void updateScoreLabel() {
        if (sportTypeJComboBox.getSelectedItem() != SportType.DOCK_DIVING) {
            scoreLabel.setText("Score:");
            return;
        }

        DockDiscipline discipline = (DockDiscipline) dockDisciplineBox.getSelectedItem();
        if (discipline == DockDiscipline.HYDRO_DASH) {
            scoreLabel.setText("Score (sec):");
        } else {
            scoreLabel.setText("Score (ft):");
        }
    }

    private void updateDefaultSanctioning() {
        if (sportTypeJComboBox.getSelectedItem() != SportType.DOCK_DIVING) {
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
}
