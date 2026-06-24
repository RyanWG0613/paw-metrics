import javax.swing.*;
import javax.swing.border.Border;
import java.awt.*;

/**
 * Compact horizontal metadata strip beneath the dog identity block on the dashboard.
 */
public class AtAGlancePanel extends JPanel {

    private static final int BAR_HEIGHT = 42;
    private static final int CORNER_RADIUS = 14;
    private static final int SECTION_PADDING_V = 5;
    private static final int SECTION_PADDING_H = 12;

    private static final Color BAR_FILL = new Color(248, 250, 253);
    private static final Color BAR_BORDER = new Color(232, 236, 242);
    private static final Color SECTION_DIVIDER = new Color(236, 239, 245);
    private static final Color PLACEHOLDER_VALUE = new Color(145, 150, 162);

    private final Dog dog;

    public AtAGlancePanel(Dog dog) {
        this.dog = dog;
        setOpaque(false);
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(2, 0, 0, 0));
        add(buildSummaryBar(), BorderLayout.NORTH);
    }

    private JPanel buildSummaryBar() {
        AtAGlanceService.SummaryData summary = AtAGlanceService.buildSummary(dog);

        JPanel bar = new RoundedPanel(CORNER_RADIUS, BAR_FILL);
        bar.setLayout(new GridLayout(1, 3));
        bar.setBorder(BorderFactory.createLineBorder(BAR_BORDER));
        bar.setPreferredSize(new Dimension(10, BAR_HEIGHT));
        bar.setMinimumSize(new Dimension(10, BAR_HEIGHT));
        bar.setMaximumSize(new Dimension(Integer.MAX_VALUE, BAR_HEIGHT));

        bar.add(createSection(
                "Primary Sport",
                summary.getPrimarySport(),
                summary.isPrimarySportPlaceholder(),
                false,
                false
        ));
        bar.add(createSection(
                "Current Title",
                summary.getCurrentTitle(),
                summary.isCurrentTitlePlaceholder(),
                true,
                false
        ));
        bar.add(createSection(
                "Last Record",
                summary.getLastRecord(),
                summary.isLastRecordPlaceholder(),
                true,
                true
        ));

        return bar;
    }

    private JPanel createSection(
            String label,
            String value,
            boolean placeholder,
            boolean showDivider,
            boolean stackedValue
    ) {
        JPanel section = new JPanel(new BorderLayout());
        section.setOpaque(false);
        section.setBorder(sectionBorder(showDivider));

        JLabel labelText = createLabel(label.toUpperCase(), true);
        JLabel valueText = createLabel(value, false);
        valueText.setForeground(placeholder ? PLACEHOLDER_VALUE : Theme.TEXT_DARK);

        if (stackedValue) {
            JPanel content = new JPanel();
            content.setOpaque(false);
            content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
            labelText.setAlignmentX(Component.LEFT_ALIGNMENT);
            valueText.setAlignmentX(Component.LEFT_ALIGNMENT);
            content.add(labelText);
            content.add(Box.createVerticalStrut(2));
            content.add(valueText);
            section.add(content, BorderLayout.CENTER);
        } else {
            JPanel line = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
            line.setOpaque(false);
            line.add(labelText);
            line.add(valueText);
            section.add(line, BorderLayout.CENTER);
        }

        return section;
    }

    private Border sectionBorder(boolean showDivider) {
        Border padding = BorderFactory.createEmptyBorder(
                SECTION_PADDING_V,
                SECTION_PADDING_H,
                SECTION_PADDING_V,
                SECTION_PADDING_H
        );
        if (!showDivider) {
            return padding;
        }
        return BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 1, 0, 0, SECTION_DIVIDER),
                padding
        );
    }

    private JLabel createLabel(String text, boolean isLabel) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.PLAIN, isLabel ? 8 : 10));
        label.setForeground(isLabel ? Theme.TEXT_SUBTLE : Theme.TEXT_DARK);
        return label;
    }
}
