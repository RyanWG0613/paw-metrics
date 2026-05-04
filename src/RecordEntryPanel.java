/*
 * @author Ryan Gordon
 * @version 03/26/2026
 *   This class should:
 *      Allow users to add enter records from the user standpoint
 *      Allow users to click "Save" to save their entries
 * */

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;

public class RecordEntryPanel extends JPanel {

    // Fields
    private Dog dog;
    private PawMetricsFrame parentFrame;

    private JComboBox<SportType> sportTypeJComboBox;
    private JTextField dateField;
    private JTextField scoreField;
    private JTextField eventNameField;
    private JTextArea notesArea;
    private JButton saveButton;

    public RecordEntryPanel(Dog dog, PawMetricsFrame parentFrame) {
        this.dog = dog;
        this.parentFrame = parentFrame;

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        buildPanel();
    }

    private void buildPanel() {
        JLabel titleLabel = new JLabel("Add Performance Record");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 20));
        add(titleLabel, BorderLayout.NORTH);

        JPanel formPanel = new JPanel();
        formPanel.setLayout(new GridLayout(7, 2, 10, 10));

        JLabel dateLabel = new JLabel("Date:");
        dateField  = new JTextField();

        JLabel sportTypeLabel = new JLabel("Sport Type:");
        sportTypeJComboBox = new JComboBox<>(SportType.values());

        JLabel scoreLabel = new JLabel("Score:");
        scoreField = new JTextField();

        JLabel eventNameLabel = new JLabel("Event Name:");
        eventNameField = new JTextField();

        JLabel notesLabel = new JLabel("Notes:");
        notesArea = new JTextArea(5, 20);
        JScrollPane notesScrollPane = new JScrollPane(notesArea);

        formPanel.add(dateLabel);
        formPanel.add(dateField);

        formPanel.add(sportTypeLabel);
        formPanel.add(sportTypeJComboBox);

        formPanel.add(scoreLabel);
        formPanel.add(scoreField);

        formPanel.add(eventNameLabel);
        formPanel.add(eventNameField);

        formPanel.add(notesLabel);
        formPanel.add(notesScrollPane);

        add(formPanel, BorderLayout.CENTER);

        saveButton = new JButton("Save Record");
        saveButton.addActionListener(e -> saveRecord());

        JButton backButton = new JButton("Back");
        backButton.addActionListener(e -> parentFrame.returnToPreviousView());

        JPanel buttonPanel = new JPanel();
        buttonPanel.add(backButton);
        buttonPanel.add(saveButton);

        add(buttonPanel, BorderLayout.SOUTH);
    }

    private void saveRecord() {
        try {
            String date = dateField.getText().trim();
            SportType sportType = (SportType) sportTypeJComboBox.getSelectedItem();
            double score = Double.parseDouble(scoreField.getText().trim());
            String eventName = eventNameField.getText().trim();
            String notes = notesArea.getText().trim();

            PerformanceRecord newRecord = new PerformanceRecord(
                    date,
                    sportType,
                    score,
                    eventName,
                    notes
            );

            dog.addRecord(newRecord);

            DataManager dataManager = new DataManager();
            ArrayList<Dog> dogs = new ArrayList<>();
            dogs.add(dog);
            dataManager.saveDogs(dogs);

            JOptionPane.showMessageDialog(this, "Record saved successfully.");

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
        notesArea.setText("");
        sportTypeJComboBox.setSelectedIndex(0);
    }
}
