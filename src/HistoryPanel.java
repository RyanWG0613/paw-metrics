/*
 * @author Ryan Gordon
 * @version 03/26/2026
 *   This class should:
 *      Show all entries from most recent to last entered
 * */

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class HistoryPanel extends JPanel {

    private Dog dog;
    private JPanel recordsListPanel;
    private PawMetricsFrame parentFrame;
    private JButton addRecordButton;
    private JButton deleteRecordButton;

    private String returnView = "Dashboard";

    public HistoryPanel(Dog dog, PawMetricsFrame parentFrame) {
        this.dog = dog;
        this.parentFrame = parentFrame;

        setLayout(new BorderLayout(10, 10));
        setBorder(new EmptyBorder(10, 10, 10, 10));

        buildPanel();
    }

    private void buildPanel() {
        JLabel titleLabel = new JLabel("Performance History");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 20));
        titleLabel.setForeground(new Color(30, 90, 160));
        add(titleLabel, BorderLayout.NORTH);

        recordsListPanel = new JPanel();
        recordsListPanel.setLayout(new BoxLayout(recordsListPanel, BoxLayout.Y_AXIS));

        List<PerformanceRecord> records = new ArrayList<>(dog.getListOfRecords());
        records.sort((r1, r2) -> r2.getDate().compareTo(r1.getDate()));

        if (records.isEmpty()) {
            JLabel emptyLabel = new JLabel("No records added yet.");
            emptyLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
            recordsListPanel.add(emptyLabel);
        } else {
            for (PerformanceRecord record : records) {

                JPanel recordPanel = new JPanel();
                recordPanel.setLayout(new BoxLayout(recordPanel, BoxLayout.Y_AXIS));
                recordPanel.setBackground(Color.WHITE);

                recordPanel.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(new Color(220, 220, 220)),
                        BorderFactory.createEmptyBorder(12, 12, 12, 12)
                ));
                recordPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

                recordsListPanel.add(recordPanel);
                recordsListPanel.add(Box.createVerticalStrut(12));

                JLabel scoreLabel = new JLabel(record.getScore() + " " + record.getUnit());
                scoreLabel.setFont(new Font("Arial", Font.BOLD, 20));
                scoreLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
                scoreLabel.setForeground(new Color(34, 139, 34));

                JLabel sportLabel = new JLabel(record.getSportType().toString());
                sportLabel.setFont(new Font("Arial", Font.BOLD, 14));
                sportLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

                JLabel dateLabel = new JLabel(record.getDate());
                dateLabel.setFont(new Font("Arial", Font.PLAIN, 12));
                dateLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

                JLabel eventLabel = new JLabel(record.getEventName());
                eventLabel.setFont(new Font("Arial", Font.PLAIN, 12));
                eventLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

                JLabel notesLabel = new JLabel(record.getNotes());
                notesLabel.setFont(new Font("Arial", Font.ITALIC, 12));
                notesLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

                recordPanel.add(scoreLabel);
                recordPanel.add(Box.createVerticalStrut(5));
                recordPanel.add(sportLabel);
                recordPanel.add(Box.createVerticalStrut(5));
                recordPanel.add(dateLabel);
                recordPanel.add(Box.createVerticalStrut(5));
                recordPanel.add(eventLabel);
                recordPanel.add(Box.createVerticalStrut(5));
                recordPanel.add(notesLabel);

                recordsListPanel.add(recordPanel);
                recordsListPanel.add(Box.createVerticalStrut(10));
            }
        }

        JScrollPane scrollPane = new JScrollPane(recordsListPanel);
        add(scrollPane, BorderLayout.CENTER);

        addRecordButton = new JButton("Add Record");
        deleteRecordButton = new JButton("Delete Record");

        addRecordButton.addActionListener(e -> parentFrame.showRecordEntry("History"));
        deleteRecordButton.addActionListener(e ->
        {
            parentFrame.setReturnView("History");
            parentFrame.showDeleteRecordPanel();
        });

        JPanel buttonPanel = new JPanel();
        buttonPanel.add(addRecordButton);
        buttonPanel.add(deleteRecordButton);

        add(buttonPanel, BorderLayout.SOUTH);
    }

    public void refreshPanel() {
        removeAll();
        buildPanel();
        revalidate();
        repaint();
    }
}
