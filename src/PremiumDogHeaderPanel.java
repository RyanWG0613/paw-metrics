import javax.swing.*;
import java.awt.*;

/**
 * Shared premium dog header used on the dashboard and profile.
 */
public final class PremiumDogHeaderPanel {

    public static final int PHOTO_SIZE = 148;
    public static final int PHOTO_FRAME_SIZE = PHOTO_SIZE + 10;
    /** Shared outer inset for dashboard/profile content areas. */
    public static final Insets PAGE_CONTENT_INSETS = new Insets(12, 20, 20, 20);

    private PremiumDogHeaderPanel() {}

    public static JPanel buildWithPhotoPicker(
            Dog dog,
            Component statusDialogParent,
            Runnable onPhotoChanged,
            Runnable onStatusChanged
    ) {
        ProfilePhotoPickerPanel photoPicker = new ProfilePhotoPickerPanel(dog, onPhotoChanged);
        return build(dog, photoPicker, statusDialogParent, onStatusChanged);
    }

    /**
     * Places optional trailing actions to the right without shifting the identity block downward.
     */
    public static JPanel buildPageRow(JPanel identityHeader, JComponent trailingActions) {
        if (trailingActions == null) {
            return identityHeader;
        }

        JPanel row = new JPanel();
        row.setLayout(new BoxLayout(row, BoxLayout.X_AXIS));
        row.setOpaque(false);
        row.setAlignmentY(Component.TOP_ALIGNMENT);
        identityHeader.setAlignmentY(Component.TOP_ALIGNMENT);
        row.add(identityHeader);
        row.add(Box.createHorizontalGlue());
        trailingActions.setAlignmentY(Component.TOP_ALIGNMENT);
        row.add(trailingActions);
        return row;
    }

    public static JPanel build(
            Dog dog,
            JComponent photoComponent,
            Component statusDialogParent,
            Runnable onStatusChanged
    ) {
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
        header.setAlignmentY(Component.TOP_ALIGNMENT);

        JPanel photoWrapper = new JPanel(new BorderLayout());
        photoWrapper.setOpaque(false);
        photoWrapper.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 18));
        photoWrapper.add(photoComponent, BorderLayout.NORTH);

        JPanel textPanel = new JPanel();
        textPanel.setOpaque(false);
        textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));
        textPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        textPanel.setAlignmentY(Component.TOP_ALIGNMENT);

        textPanel.add(createNameBlock(dog.getDogName()));
        addTitleLine(textPanel, dog);
        textPanel.add(Box.createVerticalStrut(6));

        JLabel infoLabel = new JLabel(dog.getBreed() + " \u2022 Age " + dog.getAge());
        infoLabel.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        infoLabel.setForeground(new Color(85, 88, 98));
        infoLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        textPanel.add(infoLabel);

        addOptionalLine(textPanel, dog.getRegisteredNameDisplay(), false);
        addOptionalLine(textPanel, dog.getTeamName(), true);

        JPanel statusRow = DogStatusUi.createStatusRow(dog, statusDialogParent, onStatusChanged);
        statusRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        textPanel.add(Box.createVerticalStrut(10));
        textPanel.add(statusRow);

        JPanel textHolder = new JPanel(new BorderLayout());
        textHolder.setOpaque(false);
        textHolder.add(textPanel, BorderLayout.NORTH);

        header.add(photoWrapper, BorderLayout.WEST);
        header.add(textHolder, BorderLayout.CENTER);
        return header;
    }

    private static void addTitleLine(JPanel panel, Dog dog) {
        TitleHighlightHelper.FeaturedTitle featured = TitleHighlightHelper.getFeaturedTitle(dog);
        if (featured == null) {
            JLabel placeholder = new JLabel("Building toward first title");
            placeholder.setFont(new Font("Segoe UI", Font.BOLD, 17));
            placeholder.setForeground(Theme.TEXT_SUBTLE);
            placeholder.setAlignmentX(Component.LEFT_ALIGNMENT);
            panel.add(Box.createVerticalStrut(4));
            panel.add(placeholder);
            return;
        }

        JLabel titleLabel = new JLabel(featured.getTitleName());
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        titleLabel.setForeground(featured.isEarned() ? new Color(176, 132, 18) : new Color(70, 78, 95));
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(Box.createVerticalStrut(4));
        panel.add(titleLabel);

        if (!featured.isEarned()) {
            JLabel subtitle = new JLabel(featured.getDisciplineName() + "  \u2022  " + featured.getSubtitle());
            subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 13));
            subtitle.setForeground(Theme.TEXT_SUBTLE);
            subtitle.setAlignmentX(Component.LEFT_ALIGNMENT);
            panel.add(Box.createVerticalStrut(2));
            panel.add(subtitle);
        }
    }

    private static JPanel createNameBlock(String dogName) {
        JLabel shadowLabel = new JLabel(dogName);
        shadowLabel.setFont(new Font("Segoe UI", Font.BOLD, 38));
        shadowLabel.setForeground(new Color(0, 0, 0, 22));

        JLabel nameLabel = new JLabel(dogName);
        nameLabel.setFont(new Font("Segoe UI", Font.BOLD, 38));
        nameLabel.setForeground(new Color(22, 26, 38));

        JPanel nameWrapper = new JPanel(null);
        nameWrapper.setOpaque(false);
        nameWrapper.setPreferredSize(new Dimension(420, 48));
        nameWrapper.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));
        nameWrapper.setAlignmentX(Component.LEFT_ALIGNMENT);

        shadowLabel.setBounds(1, 2, 420, 46);
        nameLabel.setBounds(0, 0, 420, 46);
        nameWrapper.add(shadowLabel);
        nameWrapper.add(nameLabel);
        return nameWrapper;
    }

    private static void addOptionalLine(JPanel panel, String value, boolean italic) {
        if (value == null || value.trim().isEmpty()) {
            return;
        }

        JLabel label = new JLabel(value.trim());
        label.setFont(italic
                ? new Font("Segoe UI", Font.ITALIC, 14)
                : Theme.FONT_UI_14);
        label.setForeground(Theme.TEXT_SUBTLE);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(Box.createVerticalStrut(4));
        panel.add(label);
    }
}
