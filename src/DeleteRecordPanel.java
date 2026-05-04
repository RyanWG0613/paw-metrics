/*
 * @author Ryan Gordon
 * @version 03/30/2026
 *   This class should:
 *      Allow users to add delete records from the user standpoint
 *      Allow users to click "Delete" to delete their entries from a selection of all entries
 * */

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;

public class DeleteRecordPanel extends JPanel
{
    private Dog dog;
    private PawMetricsFrame parentFrame;

    private JComboBox<PerformanceRecord> recordSelectorComboBox;
    private JButton deleteButton;

    public DeleteRecordPanel(Dog dog, PawMetricsFrame parentFrame)
    {
        this.dog = dog;
        this.parentFrame = parentFrame;

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        buildPanel();
    }

    private void buildPanel()
    {
        JLabel titleLabel = new JLabel("Delete Performance Record");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 20));
        add(titleLabel, BorderLayout.NORTH);

        JPanel formPanel = new JPanel();
        formPanel.setLayout(new GridLayout(1, 2, 10, 10));

        JLabel recordSelectorLabel = new JLabel("Select Record:");
        recordSelectorComboBox = new JComboBox<>();
        refreshRecordSelector();

        formPanel.add(recordSelectorLabel);
        formPanel.add(recordSelectorComboBox);

        add(formPanel, BorderLayout.CENTER);

        deleteButton = new JButton("Delete Record");
        deleteButton.addActionListener(e -> deleteRecord());

        JButton backButton = new JButton("Back");
        backButton.addActionListener(e -> parentFrame.returnToPreviousView());

        JPanel buttonPanel = new JPanel();
        buttonPanel.add(backButton);
        buttonPanel.add(deleteButton);

        add(buttonPanel, BorderLayout.SOUTH);
    }

    private void deleteRecord()
    {
        PerformanceRecord selectedRecord =
                (PerformanceRecord) recordSelectorComboBox.getSelectedItem();

        if (selectedRecord == null)
        {
            JOptionPane.showMessageDialog(this, "Please select a record to delete.");
            return;
        }

        dog.getRecords().remove(selectedRecord);
        if (dog.getListOfRecords().isEmpty()) {
            dog.getListOfAchievements().clear();
        }

        DataManager dataManager = new DataManager();
        ArrayList<Dog> dogs = new ArrayList<>();
        dogs.add(dog);
        dataManager.saveDogs(dogs);

        JOptionPane.showMessageDialog(this, "Record deleted successfully.");

        parentFrame.returnToPreviousView();
    }

    private void refreshRecordSelector()
    {
        recordSelectorComboBox.removeAllItems();

        for (PerformanceRecord record : dog.getRecords())
        {
            recordSelectorComboBox.addItem(record);
        }
    }

    public void refreshPanel() {
        removeAll();
        buildPanel();
        revalidate();
        repaint();
    }
}
