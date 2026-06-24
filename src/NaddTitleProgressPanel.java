import javax.swing.*;
import java.awt.*;

/**
 * Manual NADD title/leg tracker for the dog profile.
 */
public class NaddTitleProgressPanel extends JPanel {

    private final Dog dog;
    private final PawMetricsFrame parentFrame;

    private JPanel trackerListPanel;

    public NaddTitleProgressPanel(Dog dog, PawMetricsFrame parentFrame) {
        this.dog = dog;
        this.parentFrame = parentFrame;

        setOpaque(false);
        setLayout(new BorderLayout(0, 10));
        buildPanel();
    }

    public void refreshPanel() {
        buildPanel();
        revalidate();
        repaint();
    }

    private void buildPanel() {
        removeAll();

        trackerListPanel = new JPanel();
        trackerListPanel.setOpaque(false);
        trackerListPanel.setLayout(new BoxLayout(trackerListPanel, BoxLayout.Y_AXIS));

        if (dog.getNaddTitleProgress().isEmpty()) {
            trackerListPanel.add(createEmptyLabel(
                    "Add a title to track legs toward your next NADD badge."
            ));
        } else {
            for (NaddTitleProgress tracker : dog.getNaddTitleProgress()) {
                trackerListPanel.add(createTrackerRow(tracker));
                trackerListPanel.add(Box.createVerticalStrut(6));
            }
        }

        JScrollPane scrollPane = new JScrollPane(trackerListPanel);
        scrollPane.setBorder(null);
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);
        scrollPane.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPane.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED);
        scrollPane.setPreferredSize(new Dimension(0, 72));
        scrollPane.setMaximumSize(new Dimension(Integer.MAX_VALUE, 72));

        JButton addButton = new JButton("Add Title");
        addButton.setFont(Theme.FONT_UI_13_BOLD);
        addButton.addActionListener(e -> showAddTitleDialog());

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        buttonPanel.setOpaque(false);
        buttonPanel.add(addButton);

        add(scrollPane, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);
    }

    private JLabel createEmptyLabel(String message) {
        JLabel label = new JLabel(message);
        label.setFont(Theme.FONT_UI_13);
        label.setForeground(Theme.TEXT_SUBTLE);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        label.setBorder(BorderFactory.createEmptyBorder(4, 0, 0, 0));
        return label;
    }

    private JPanel createTrackerRow(NaddTitleProgress tracker) {
        JPanel row = new JPanel(new BorderLayout(8, 0));
        row.setOpaque(false);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));
        row.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel textPanel = new JPanel();
        textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));
        textPanel.setOpaque(false);

        JLabel titleLabel = new JLabel(tracker.getTitleName());
        titleLabel.setFont(Theme.FONT_UI_13_BOLD);
        titleLabel.setForeground(tracker.isComplete() ? new Color(36, 138, 96) : Theme.TEXT_DARK);

        JLabel metaLabel = new JLabel(
                tracker.getDiscipline().getDisplayName() + "  •  " + tracker.getProgressLabel()
                        + (tracker.isComplete() ? "  •  Complete" : "")
        );
        metaLabel.setFont(Theme.FONT_UI_13);
        metaLabel.setForeground(Theme.TEXT_SUBTLE);

        textPanel.add(titleLabel);
        textPanel.add(Box.createVerticalStrut(2));
        textPanel.add(metaLabel);

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.RIGHT, 4, 0));
        controls.setOpaque(false);

        JButton minusButton = new JButton("-");
        minusButton.setMargin(new Insets(2, 8, 2, 8));
        minusButton.addActionListener(e -> {
            tracker.decrementLeg();
            saveAndRefresh();
        });

        JButton plusButton = new JButton("+");
        plusButton.setMargin(new Insets(2, 8, 2, 8));
        plusButton.addActionListener(e -> {
            tracker.incrementLeg();
            saveAndRefresh();
        });

        JButton editButton = new JButton("Edit");
        editButton.setFont(Theme.FONT_UI_13);
        editButton.addActionListener(e -> showEditTitleDialog(tracker));

        JButton removeButton = new JButton("Remove");
        removeButton.setFont(Theme.FONT_UI_13);
        removeButton.addActionListener(e -> {
            dog.removeNaddTitleProgressById(tracker.getId());
            saveAndRefresh();
        });

        controls.add(minusButton);
        controls.add(plusButton);
        controls.add(editButton);
        controls.add(removeButton);

        row.add(textPanel, BorderLayout.CENTER);
        row.add(controls, BorderLayout.EAST);
        return row;
    }

    private void showAddTitleDialog() {
        showTitleDialog(null);
    }

    private void showEditTitleDialog(NaddTitleProgress tracker) {
        showTitleDialog(tracker);
    }

    private void showTitleDialog(NaddTitleProgress existing) {
        boolean isEdit = existing != null;

        JTextField titleField = new JTextField(existing != null ? existing.getTitleName() : "", 20);
        JComboBox<DockDiscipline> disciplineBox = new JComboBox<>(DockDiscipline.selectableValues());
        int defaultLegsRequired = existing != null ? existing.getLegsRequired() : 3;
        JSpinner legsRequiredSpinner = new JSpinner(new SpinnerNumberModel(defaultLegsRequired, 1, 99, 1));
        JTextField notesField = new JTextField(existing != null ? existing.getNotes() : "", 20);

        if (existing != null) {
            disciplineBox.setSelectedItem(existing.getDiscipline());
        }

        JPanel form = new JPanel(new GridLayout(4, 2, 8, 8));
        form.add(new JLabel("Title name:"));
        form.add(titleField);
        form.add(new JLabel("Discipline:"));
        form.add(disciplineBox);
        form.add(new JLabel("Legs required:"));
        form.add(legsRequiredSpinner);
        form.add(new JLabel("Notes (optional):"));
        form.add(notesField);

        int result = JOptionPane.showConfirmDialog(
                this,
                form,
                isEdit ? "Edit NADD Title Tracker" : "Add NADD Title Tracker",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );

        if (result != JOptionPane.OK_OPTION) {
            return;
        }

        String titleName = titleField.getText().trim();
        if (titleName.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter a title name.");
            return;
        }

        DockDiscipline discipline = (DockDiscipline) disciplineBox.getSelectedItem();
        int legsRequired = (Integer) legsRequiredSpinner.getValue();
        String notes = notesField.getText().trim();

        if (isEdit) {
            existing.setTitleName(titleName);
            existing.setDiscipline(discipline);
            existing.setLegsRequired(legsRequired);
            existing.setNotes(notes);
            if (existing.getLegsEarned() > legsRequired) {
                existing.setLegsEarned(legsRequired);
            }
        } else {
            dog.addNaddTitleProgress(new NaddTitleProgress(
                    null,
                    discipline,
                    titleName,
                    0,
                    legsRequired,
                    notes
            ));
        }

        saveAndRefresh();
    }

    private void saveAndRefresh() {
        new DataManager().saveDogs(parentFrame.getDogs());
        refreshPanel();
    }
}
