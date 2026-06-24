/*
 * @author Ryan Gordon
 * @version 03/30/2026
 *   This class should:
 *      Allow users to add delete records from the user standpoint
 *      Allow users to click "Delete" to delete their entries from a selection of all entries
 * */

import javax.swing.*;
import java.awt.*;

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
        setOpaque(false);

        buildPanel();
    }

    private void buildPanel()
    {
        JLabel titleLabel = new JLabel("Delete Performance Record");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        titleLabel.setForeground(new Color(34, 34, 34));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(2, 2, 8, 0));
        add(titleLabel, BorderLayout.NORTH);

        JPanel formCard = new RoundedPanel(24, Color.WHITE);
        formCard.setLayout(new BorderLayout());
        formCard.setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));

        JPanel formPanel = new JPanel(new GridLayout(1, 2, 10, 10));
        formPanel.setOpaque(false);

        JLabel recordSelectorLabel = new JLabel("Select Record:");
        recordSelectorLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        recordSelectorLabel.setForeground(new Color(68, 68, 68));
        recordSelectorComboBox = new JComboBox<>();
        refreshRecordSelector();

        formPanel.add(recordSelectorLabel);
        formPanel.add(recordSelectorComboBox);

        formCard.add(formPanel, BorderLayout.CENTER);
        add(formCard, BorderLayout.CENTER);

        deleteButton = new JButton("Delete Record");
        deleteButton.addActionListener(e -> deleteRecord());

        JButton backButton = new JButton("Back");
        backButton.addActionListener(e -> parentFrame.returnToPreviousView());

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttonPanel.setOpaque(false);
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

        new GoalCalculator().recalculateAll(dog);

        AchievementEngine achievementEngine = new AchievementEngine();
        achievementEngine.recalculateAchievements(dog);

        DataManager dataManager = new DataManager();
        dataManager.saveDogs(parentFrame.getDogs());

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
