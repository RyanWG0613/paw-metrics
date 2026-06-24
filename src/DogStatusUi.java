import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * Shared status pill row for dashboard and dog profile headers.
 */
public final class DogStatusUi {

    private DogStatusUi() {}

    public static JPanel createStatusRow(Dog dog, Component dialogParent, Runnable onStatusChanged) {
        DogStatus status = dog.getStatus();

        JLabel statusTextLabel = new JLabel("Status: ");
        statusTextLabel.setFont(new Font("Segoe UI", Font.BOLD, 17));
        statusTextLabel.setForeground(new Color(35, 35, 35));
        statusTextLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel statusValueLabel = new JLabel(status.getDisplayName());
        statusValueLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        statusValueLabel.setForeground(status.getTextColor());
        statusValueLabel.setBorder(BorderFactory.createEmptyBorder(1, 2, 2, 10));

        StatusIndicator statusIndicator = new StatusIndicator(
                status.getIndicatorColor(),
                status.isAnimatedIndicator()
        );

        Color baseBackground = status.getPillBackground();
        RoundedPanel statusPill = new RoundedPanel(14, baseBackground);
        statusPill.setLayout(new FlowLayout(FlowLayout.CENTER, 4, 6));
        int pillWidth = Math.max(108, statusValueLabel.getPreferredSize().width + 44);
        statusPill.setPreferredSize(new Dimension(pillWidth, 32));
        statusPill.add(statusIndicator);
        statusPill.add(statusValueLabel);
        statusPill.setToolTipText("Click to change status");

        wireStatusPicker(
                statusPill,
                statusIndicator,
                statusValueLabel,
                dialogParent,
                dog,
                baseBackground,
                hoverPillBackground(baseBackground),
                onStatusChanged
        );

        JPanel statusRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        statusRow.setOpaque(false);
        statusRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        statusRow.add(statusTextLabel);
        statusRow.add(Box.createHorizontalStrut(4));

        JPanel pillWrapper = new JPanel(new BorderLayout());
        pillWrapper.setOpaque(false);
        pillWrapper.setBorder(BorderFactory.createEmptyBorder(2, 0, 0, 0));
        pillWrapper.add(statusPill, BorderLayout.CENTER);

        statusRow.add(pillWrapper);
        return statusRow;
    }

    public static boolean showStatusChangeDialog(Component parent, Dog dog) {
        JComboBox<DogStatus> statusBox = new JComboBox<>(DogStatus.values());
        statusBox.setSelectedItem(dog.getStatus());

        int result = JOptionPane.showConfirmDialog(
                parent,
                statusBox,
                "Change Dog Status",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );

        if (result != JOptionPane.OK_OPTION) {
            return false;
        }

        DogStatus selected = (DogStatus) statusBox.getSelectedItem();
        if (selected == null || selected == dog.getStatus()) {
            return false;
        }

        dog.setStatus(selected);
        return true;
    }

    private static void wireStatusPicker(
            RoundedPanel statusPill,
            StatusIndicator statusIndicator,
            JLabel statusValueLabel,
            Component dialogParent,
            Dog dog,
            Color baseBackground,
            Color hoverBackground,
            Runnable onStatusChanged
    ) {
        JComponent[] clickableParts = {statusPill, statusIndicator, statusValueLabel};

        MouseAdapter interaction = new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                setStatusPillHovered(statusPill, hoverBackground, true);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                if (!isMouseOverComponents(e, clickableParts)) {
                    setStatusPillHovered(statusPill, baseBackground, false);
                }
            }

            @Override
            public void mouseClicked(MouseEvent e) {
                if (showStatusChangeDialog(dialogParent, dog)) {
                    onStatusChanged.run();
                }
            }
        };

        for (JComponent component : clickableParts) {
            component.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            component.addMouseListener(interaction);
        }
    }

    private static void setStatusPillHovered(RoundedPanel statusPill, Color background, boolean hovered) {
        statusPill.setFillColor(background);
        statusPill.setHoverHighlight(hovered);
    }

    private static boolean isMouseOverComponents(MouseEvent event, JComponent... components) {
        Point screenPoint = event.getLocationOnScreen();
        for (JComponent component : components) {
            Point localPoint = new Point(screenPoint);
            SwingUtilities.convertPointFromScreen(localPoint, component);
            if (component.contains(localPoint)) {
                return true;
            }
        }
        return false;
    }

    private static Color hoverPillBackground(Color base) {
        return new Color(
                Math.min(255, base.getRed() + 10),
                Math.min(255, base.getGreen() + 10),
                Math.min(255, base.getBlue() + 10),
                base.getAlpha()
        );
    }
}
