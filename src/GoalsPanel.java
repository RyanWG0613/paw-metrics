import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Dashboard goals section with add, progress bars, and completion.
 */
public class GoalsPanel extends JPanel {

    private static final int MAX_GOALS = 6;

    private final Dog dog;
    private final PawMetricsFrame parentFrame;
    private final GoalCalculator goalCalculator = new GoalCalculator();

    private JPanel goalsListPanel;

    public GoalsPanel(Dog dog, PawMetricsFrame parentFrame) {
        this.dog = dog;
        this.parentFrame = parentFrame;

        setOpaque(false);
        setLayout(new BorderLayout(0, 10));
        buildPanel();
    }

    private void buildPanel() {
        removeAll();

        goalsListPanel = new JPanel();
        goalsListPanel.setOpaque(false);
        goalsListPanel.setLayout(new BoxLayout(goalsListPanel, BoxLayout.Y_AXIS));

        ArrayList<Goal> goals = dog.getGoals();
        if (goals.isEmpty()) {
            JLabel emptyLabel = new JLabel(EmptyStateCopy.NO_GOALS);
            emptyLabel.setFont(Theme.FONT_UI_13);
            emptyLabel.setForeground(new Color(115, 120, 135));
            emptyLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
            emptyLabel.setBorder(BorderFactory.createEmptyBorder(8, 0, 0, 0));
            goalsListPanel.add(emptyLabel);
        } else {
            for (Goal goal : goals) {
                goalsListPanel.add(createGoalCard(goal));
                goalsListPanel.add(Box.createVerticalStrut(10));
            }
        }

        JScrollPane scrollPane = new JScrollPane(goalsListPanel);
        scrollPane.setBorder(null);
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);

        JButton addGoalButton = new JButton("Add Goal");
        addGoalButton.setFont(Theme.FONT_UI_13_BOLD);
        addGoalButton.addActionListener(e -> showAddGoalDialog());

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        buttonPanel.setOpaque(false);
        buttonPanel.add(addGoalButton);

        add(scrollPane, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);
    }

    private JPanel createGoalCard(Goal goal) {
        GoalProgress progress = goalCalculator.calculate(dog, goal);
        boolean completed = progress.isCompleted();

        RoundedPanel card = new RoundedPanel(16, new Color(252, 253, 255));
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 150));

        JPanel headerRow = new JPanel(new BorderLayout(8, 0));
        headerRow.setOpaque(false);
        headerRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        headerRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));

        JLabel titleLabel = new JLabel(goal.getDescription());
        titleLabel.setFont(Theme.FONT_UI_13_BOLD);
        titleLabel.setForeground(completed ? new Color(36, 138, 96) : new Color(45, 50, 65));
        headerRow.add(titleLabel, BorderLayout.CENTER);

        JLabel statusChip = new JLabel(completed ? "Completed" : "In Progress");
        statusChip.setFont(new Font("Segoe UI", Font.BOLD, 10));
        statusChip.setForeground(completed ? new Color(36, 138, 96) : new Color(43, 103, 246));
        statusChip.setBorder(BorderFactory.createEmptyBorder(2, 8, 2, 8));
        statusChip.setOpaque(true);
        statusChip.setBackground(completed ? new Color(232, 248, 240) : new Color(235, 242, 255));
        headerRow.add(statusChip, BorderLayout.EAST);

        String targetText = formatTarget(goal);
        JLabel targetLabel = new JLabel(targetText);
        targetLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        targetLabel.setForeground(Theme.TEXT_SUBTLE);
        targetLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        ProgressBarPanel bar = new ProgressBarPanel(
                progress.getPercent(),
                completed ? new Color(36, 138, 96) : new Color(43, 103, 246)
        );
        bar.setPreferredSize(new Dimension(220, 10));
        bar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 10));
        bar.setAlignmentX(Component.LEFT_ALIGNMENT);

        String progressText = progress.getProgressLabel();
        if (goal.getSportType() == SportType.DOCK_DIVING && goal.getDockDiscipline() != null) {
            progressText = goal.getDockDiscipline().getDisplayName() + "  \u2022  " + progressText;
        }

        JLabel progressLabel = new JLabel(progressText);
        progressLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        progressLabel.setForeground(new Color(110, 115, 130));
        progressLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 4, 0));
        actionPanel.setOpaque(false);
        actionPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        if (!goal.isScoreGoal() && !completed) {
            JButton completeButton = new JButton("Done");
            completeButton.setFont(Theme.FONT_UI_13);
            completeButton.addActionListener(e -> {
                goal.setCompleted(true);
                saveAndRefresh();
            });
            actionPanel.add(completeButton);
        }
        JButton deleteButton = new JButton("Remove");
        deleteButton.setFont(Theme.FONT_UI_13);
        deleteButton.addActionListener(e -> {
            dog.removeGoalById(goal.getId());
            saveAndRefresh();
        });
        actionPanel.add(deleteButton);

        card.add(headerRow);
        card.add(Box.createVerticalStrut(4));
        card.add(targetLabel);
        card.add(Box.createVerticalStrut(8));
        card.add(bar);
        card.add(Box.createVerticalStrut(4));
        card.add(progressLabel);
        card.add(Box.createVerticalStrut(6));
        card.add(actionPanel);
        return card;
    }

    private String formatTarget(Goal goal) {
        if (!goal.isScoreGoal()) {
            return "General goal";
        }
        String sport = goal.getSportType() != null ? goal.getSportType().getDisplayName() : "Sport";
        return "Target: " + DockScoreFormatter.formatPlainScore(goal.getTargetScore(), goal.getSportType().getUnit())
                + "  \u2022  " + sport;
    }

    private void showAddGoalDialog() {
        if (dog.getGoals().size() >= MAX_GOALS) {
            JOptionPane.showMessageDialog(
                    this,
                    "You can track up to " + MAX_GOALS + " goals at a time."
            );
            return;
        }

        JTextField descriptionField = new JTextField();
        JComboBox<String> sportComboBox = new JComboBox<>();
        sportComboBox.addItem("None (general goal)");
        for (SportType sport : SportType.values()) {
            sportComboBox.addItem(sport.getDisplayName());
        }
        JComboBox<DockDiscipline> disciplineComboBox = new JComboBox<>(DockDiscipline.selectableValues());
        disciplineComboBox.setSelectedItem(DockDiscipline.DISTANCE);
        disciplineComboBox.setEnabled(false);
        JTextField targetField = new JTextField();
        targetField.setEnabled(false);

        sportComboBox.addActionListener(e -> {
            boolean scoreGoal = sportComboBox.getSelectedIndex() > 0;
            boolean dockGoal = scoreGoal && isDockSportSelected(sportComboBox);
            targetField.setEnabled(scoreGoal);
            disciplineComboBox.setEnabled(dockGoal);
            if (!scoreGoal) {
                targetField.setText("");
            }
        });

        JPanel form = new JPanel(new GridLayout(4, 2, 10, 10));
        form.add(new JLabel("Goal:"));
        form.add(descriptionField);
        form.add(new JLabel("Sport (optional):"));
        form.add(sportComboBox);
        form.add(new JLabel("NADD discipline:"));
        form.add(disciplineComboBox);
        form.add(new JLabel("Target score:"));
        form.add(targetField);

        int result = JOptionPane.showConfirmDialog(
                this,
                form,
                "Add Goal",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );

        if (result != JOptionPane.OK_OPTION) {
            return;
        }

        String description = descriptionField.getText().trim();
        if (description.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter a goal description.");
            return;
        }

        SportType sportType = null;
        DockDiscipline dockDiscipline = null;
        double targetScore = 0;

        if (sportComboBox.getSelectedIndex() > 0) {
            String sportName = (String) sportComboBox.getSelectedItem();
            for (SportType sport : SportType.values()) {
                if (sport.getDisplayName().equals(sportName)) {
                    sportType = sport;
                    break;
                }
            }

            if (sportType == SportType.DOCK_DIVING) {
                dockDiscipline = (DockDiscipline) disciplineComboBox.getSelectedItem();
            }

            String targetText = targetField.getText().trim();
            if (targetText.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Enter a target score for sport goals.");
                return;
            }

            try {
                targetScore = Double.parseDouble(targetText);
                if (targetScore <= 0) {
                    JOptionPane.showMessageDialog(this, "Target score must be greater than zero.");
                    return;
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Target score must be a valid number.");
                return;
            }
        }

        Goal goal = new Goal(description, sportType, dockDiscipline, targetScore);
        dog.addGoal(goal);
        goalCalculator.syncCompletion(dog, goal);
        saveAndRefresh();
    }

    private void saveAndRefresh() {
        GoalCalculator calculator = new GoalCalculator();
        for (Goal goal : dog.getGoals()) {
            calculator.syncCompletion(dog, goal);
        }

        List<Achievement> newUnlocks = new AchievementEngine().evaluateMissingAchievements(dog);

        DataManager dataManager = new DataManager();
        dataManager.saveDogs(parentFrame.getDogs());
        refreshPanel();
        parentFrame.refreshDashboardPanel();

        if (!newUnlocks.isEmpty()) {
            CelebrationDialog.show(this, dog, false, null, newUnlocks);
        }
    }

    public void refreshPanel() {
        buildPanel();
        revalidate();
        repaint();
    }

    private boolean isDockSportSelected(JComboBox<String> sportComboBox) {
        if (sportComboBox.getSelectedIndex() <= 0) {
            return false;
        }
        return SportType.DOCK_DIVING.getDisplayName().equals(sportComboBox.getSelectedItem());
    }
}
