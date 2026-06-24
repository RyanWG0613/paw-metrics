import javax.swing.*;
import java.awt.*;
import java.util.List;

/**
 * Compact chronological milestone list for the dashboard.
 */
public class LifetimeTimelinePanel extends JPanel {

    private final Dog dog;

    public LifetimeTimelinePanel(Dog dog) {
        this.dog = dog;
        setOpaque(false);
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        buildPanel();
    }

    private void buildPanel() {
        removeAll();

        List<LifetimeTimelineService.TimelineEvent> events = LifetimeTimelineService.buildEvents(dog);
        if (events.isEmpty()) {
            JLabel empty = new JLabel(EmptyStateCopy.NO_TIMELINE);
            empty.setFont(Theme.FONT_UI_13);
            empty.setForeground(Theme.TEXT_SUBTLE);
            empty.setAlignmentX(Component.LEFT_ALIGNMENT);
            add(empty);
            return;
        }

        for (LifetimeTimelineService.TimelineEvent event : events) {
            add(createRow(event));
            add(Box.createVerticalStrut(10));
        }
    }

    private JPanel createRow(LifetimeTimelineService.TimelineEvent event) {
        JPanel row = new JPanel(new BorderLayout(10, 0));
        row.setOpaque(false);
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));

        JLabel dot = new JLabel("\u2022");
        dot.setFont(new Font("Segoe UI", Font.BOLD, 18));
        dot.setForeground(Theme.ACCENT);
        dot.setPreferredSize(new Dimension(14, 24));

        JPanel text = new JPanel();
        text.setOpaque(false);
        text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));

        JLabel title = new JLabel(event.getTitle());
        title.setFont(Theme.FONT_UI_13_BOLD);
        title.setForeground(Theme.TEXT_DARK);

        JLabel detail = new JLabel(event.getDisplayDate() + "  \u2022  " + event.getDetail());
        detail.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        detail.setForeground(Theme.TEXT_SUBTLE);

        text.add(title);
        text.add(detail);

        row.add(dot, BorderLayout.WEST);
        row.add(text, BorderLayout.CENTER);
        return row;
    }
}
