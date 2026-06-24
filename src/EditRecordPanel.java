import javax.swing.*;
import java.awt.*;

/**
 * Lets the user pick a performance record to edit from History.
 */
public class EditRecordPanel extends JPanel {

    private final Dog dog;
    private final PawMetricsFrame parentFrame;

    private JComboBox<PerformanceRecord> recordSelectorComboBox;

    public EditRecordPanel(Dog dog, PawMetricsFrame parentFrame) {
        this.dog = dog;
        this.parentFrame = parentFrame;

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        setOpaque(false);

        buildPanel();
    }

    private void buildPanel() {
        JLabel titleLabel = new JLabel("Edit Performance Record");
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

        JLabel hintLabel = new JLabel("Choose a record, then click Edit Selected to update its details.");
        hintLabel.setFont(Theme.FONT_UI_13);
        hintLabel.setForeground(Theme.TEXT_SUBTLE);
        hintLabel.setBorder(BorderFactory.createEmptyBorder(12, 0, 0, 0));

        JPanel cardContent = new JPanel(new BorderLayout(0, 0));
        cardContent.setOpaque(false);
        cardContent.add(formPanel, BorderLayout.NORTH);
        cardContent.add(hintLabel, BorderLayout.SOUTH);

        formCard.add(cardContent, BorderLayout.CENTER);
        add(formCard, BorderLayout.CENTER);

        JButton editButton = new JButton("Edit Selected");
        editButton.addActionListener(e -> openSelectedRecordForEdit());

        JButton backButton = new JButton("Back");
        backButton.addActionListener(e -> parentFrame.returnToPreviousView());

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttonPanel.setOpaque(false);
        buttonPanel.add(backButton);
        buttonPanel.add(editButton);

        add(buttonPanel, BorderLayout.SOUTH);
    }

    private void openSelectedRecordForEdit() {
        PerformanceRecord selectedRecord = (PerformanceRecord) recordSelectorComboBox.getSelectedItem();

        if (selectedRecord == null) {
            JOptionPane.showMessageDialog(this, "Please select a record to edit.");
            return;
        }

        parentFrame.showRecordEdit(selectedRecord);
    }

    private void refreshRecordSelector() {
        recordSelectorComboBox.removeAllItems();

        for (PerformanceRecord record : dog.getRecords()) {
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
