import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/**
 * App settings and dog management actions moved off the nav bar.
 */
public class SettingsPanel extends JPanel {

    private final Dog dog;
    private final PawMetricsFrame parentFrame;

    public SettingsPanel(Dog dog, PawMetricsFrame parentFrame) {
        this.dog = dog;
        this.parentFrame = parentFrame;

        setLayout(new BorderLayout());
        setBorder(new EmptyBorder(12, 20, 20, 20));
        setBackground(Theme.SURFACE_BG);

        buildPanel();
    }

    public void refreshPanel() {
        removeAll();
        buildPanel();
        revalidate();
        repaint();
    }

    private void buildPanel() {
        JLabel titleLabel = new JLabel("Settings");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        titleLabel.setForeground(Theme.TEXT_DARK);
        titleLabel.setBorder(BorderFactory.createEmptyBorder(8, 0, 4, 0));

        JLabel subtitleLabel = new JLabel("Manage your dog profile, backups, and app data.");
        subtitleLabel.setFont(Theme.FONT_UI_14);
        subtitleLabel.setForeground(Theme.TEXT_SUBTLE);
        subtitleLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 18, 0));

        JPanel header = new JPanel();
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setOpaque(false);
        header.setAlignmentX(Component.LEFT_ALIGNMENT);
        header.add(titleLabel);
        header.add(subtitleLabel);

        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setOpaque(false);
        content.setAlignmentX(Component.LEFT_ALIGNMENT);
        content.add(buildSection(
                "\uD83D\uDC3E  Dog Management",
                "Update the selected dog's profile or remove them from PawMetrics.",
                new ActionRow("Edit Dog", "Change name, breed, photo, and profile details.", () -> parentFrame.showEditDogDialog()),
                new ActionRow("Delete Dog", "Permanently remove the selected dog and all of their records.", () -> parentFrame.deleteCurrentDog())
        ));
        content.add(Box.createVerticalStrut(16));
        content.add(buildSection(
                "\uD83D\uDCBE  Data / Backup",
                "Export or restore a portable backup of all dogs, records, and photos.",
                new ActionRow("Export Backup", "Save a zip file you can keep safe or import elsewhere.", () -> BackupExportDialog.show(parentFrame, parentFrame.getDogs())),
                new ActionRow("Restore Backup", "Replace or merge data from a PawMetrics backup zip.", () -> BackupImportDialog.show(parentFrame, parentFrame.getDogs(), parentFrame::applyImportedDogs))
        ));
        content.add(Box.createVerticalStrut(16));
        content.add(buildSection(
                "\uD83D\uDCAC  Feedback",
                "Tell us what is broken or what you would like PawMetrics to do next.",
                new ActionRow(
                        "Report a Bug",
                        "Describe what went wrong so it can be fixed.",
                        () -> FeedbackDialog.show(parentFrame, FeedbackDialog.FeedbackType.BUG, parentFrame.getDogs().size())
                ),
                new ActionRow(
                        "Suggest a Feature",
                        "Share an idea for a new tool or improvement.",
                        () -> FeedbackDialog.show(parentFrame, FeedbackDialog.FeedbackType.FEATURE, parentFrame.getDogs().size())
                )
        ));

        JPanel wrapper = new JPanel();
        wrapper.setLayout(new BoxLayout(wrapper, BoxLayout.Y_AXIS));
        wrapper.setOpaque(false);
        wrapper.add(header);
        wrapper.add(content);

        add(wrapper, BorderLayout.NORTH);
    }

    private JPanel buildSection(String title, String description, ActionRow... actions) {
        RoundedPanel card = new RoundedPanel(18, Theme.CARD_BG);
        card.setLayout(new BorderLayout(0, 12));
        card.setBorder(new EmptyBorder(20, 22, 22, 22));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 320));

        JLabel sectionTitle = new JLabel(title);
        sectionTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        sectionTitle.setForeground(Theme.TEXT_DARK);

        JLabel sectionDescription = new JLabel(description);
        sectionDescription.setFont(Theme.FONT_UI_14);
        sectionDescription.setForeground(Theme.TEXT_SUBTLE);

        JPanel heading = new JPanel();
        heading.setLayout(new BoxLayout(heading, BoxLayout.Y_AXIS));
        heading.setOpaque(false);
        heading.add(sectionTitle);
        heading.add(Box.createVerticalStrut(4));
        heading.add(sectionDescription);

        JPanel actionList = new JPanel();
        actionList.setLayout(new BoxLayout(actionList, BoxLayout.Y_AXIS));
        actionList.setOpaque(false);

        boolean hasDog = dog != null;
        for (int i = 0; i < actions.length; i++) {
            if (i > 0) {
                actionList.add(Box.createVerticalStrut(10));
            }
            boolean enabled = isDogAction(actions[i].label) ? hasDog : true;
            actionList.add(buildActionRow(actions[i], enabled));
        }

        card.add(heading, BorderLayout.NORTH);
        card.add(actionList, BorderLayout.CENTER);

        JPanel container = new JPanel(new BorderLayout());
        container.setOpaque(false);
        container.setMaximumSize(new Dimension(Integer.MAX_VALUE, 320));
        container.add(card, BorderLayout.CENTER);
        return container;
    }

    private boolean isDogAction(String label) {
        return "Edit Dog".equals(label) || "Delete Dog".equals(label);
    }

    private JPanel buildActionRow(ActionRow action, boolean enabled) {
        JPanel row = new JPanel(new BorderLayout(16, 0));
        row.setOpaque(false);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 56));

        JPanel textPanel = new JPanel();
        textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));
        textPanel.setOpaque(false);

        JLabel actionTitle = new JLabel(action.label);
        actionTitle.setFont(new Font("Segoe UI", Font.BOLD, 15));
        actionTitle.setForeground(Theme.TEXT_DARK);

        JLabel actionDescription = new JLabel(action.description);
        actionDescription.setFont(Theme.FONT_UI_13);
        actionDescription.setForeground(Theme.TEXT_SUBTLE);

        textPanel.add(actionTitle);
        textPanel.add(Box.createVerticalStrut(2));
        textPanel.add(actionDescription);

        JButton button = new JButton(action.label);
        button.setEnabled(enabled);
        button.setFocusPainted(false);
        button.setCursor(enabled ? new Cursor(Cursor.HAND_CURSOR) : Cursor.getDefaultCursor());
        button.addActionListener(e -> action.run.run());

        row.add(textPanel, BorderLayout.CENTER);
        row.add(button, BorderLayout.EAST);
        return row;
    }

    private static final class ActionRow {
        private final String label;
        private final String description;
        private final Runnable run;

        private ActionRow(String label, String description, Runnable run) {
            this.label = label;
            this.description = description;
            this.run = run;
        }
    }
}
