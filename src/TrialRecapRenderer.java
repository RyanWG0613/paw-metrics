import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.List;

/**
 * Renders a shareable PNG recap card for one trial/event.
 */
public final class TrialRecapRenderer {

    private static final int WIDTH = 900;
    private static final int PADDING = 48;

    private TrialRecapRenderer() {}

    public static BufferedImage render(Dog dog, TrialGroup trialGroup) {
        List<PerformanceRecord> records = trialGroup.getRecords();
        int height = 430 + records.size() * 42 + trialGroup.getBestRecordsBySport().size() * 28;

        BufferedImage card = new BufferedImage(WIDTH, height, BufferedImage.TYPE_INT_RGB);
        Graphics2D g2 = card.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        drawBackground(g2, height);
        int y = drawHeader(g2, dog, trialGroup, PADDING + 20);
        y = drawHighlights(g2, trialGroup, y);
        drawRunList(g2, records, y);
        drawFooter(g2, height);

        g2.dispose();
        return card;
    }

    private static void drawBackground(Graphics2D g2, int height) {
        GradientPaint gradient = new GradientPaint(
                0, 0, new Color(14, 22, 38),
                0, height, new Color(8, 12, 24)
        );
        g2.setPaint(gradient);
        g2.fillRect(0, 0, WIDTH, height);
    }

    private static int drawHeader(Graphics2D g2, Dog dog, TrialGroup trialGroup, int y) {
        g2.setColor(new Color(43, 103, 246));
        g2.fillRoundRect(PADDING, y, 6, 34, 6, 6);

        g2.setFont(new Font("Segoe UI", Font.BOLD, 28));
        g2.setColor(Color.WHITE);
        g2.drawString("Trial Recap", PADDING + 18, y + 24);

        g2.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        g2.setColor(new Color(170, 178, 192));
        g2.drawString("PawMetrics Event Summary", PADDING + 18, y + 46);

        y += 72;

        BufferedImage photo = ReportImageLoader.loadDogPhoto(dog, 88);
        if (photo != null) {
            g2.drawImage(photo, PADDING, y, 88, 88, null);
        }

        int textX = PADDING + (photo != null ? 104 : 0);
        g2.setFont(new Font("Segoe UI", Font.BOLD, 34));
        g2.setColor(Color.WHITE);
        g2.drawString(dog.getDogName(), textX, y + 28);

        g2.setFont(new Font("Segoe UI", Font.BOLD, 24));
        g2.drawString(trialGroup.getEventName(), textX, y + 62);

        g2.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        g2.setColor(new Color(180, 188, 202));
        String location = trialGroup.getLocation().isBlank() ? "Location not set" : trialGroup.getLocation();
        g2.drawString(location + "  •  " + trialGroup.getDateRangeLabel(), textX, y + 86);

        g2.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        g2.drawString(
                trialGroup.getRecordCount() + " runs  •  "
                        + trialGroup.getCompetitionCount() + " competition  •  "
                        + trialGroup.getPracticeCount() + " practice",
                textX,
                y + 108
        );

        return y + 130;
    }

    private static int drawHighlights(Graphics2D g2, TrialGroup trialGroup, int y) {
        List<PerformanceRecord> highlights = trialGroup.getBestRecordsBySport();
        if (highlights.isEmpty()) {
            return y;
        }

        g2.setFont(new Font("Segoe UI", Font.BOLD, 16));
        g2.setColor(new Color(120, 180, 255));
        g2.drawString("Trial Bests", PADDING, y);
        y += 24;

        g2.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        g2.setColor(Color.WHITE);
        for (PerformanceRecord record : highlights) {
            String label = record.getSportType().getDisplayName();
            if (record.getSportType() == SportType.DOCK_DIVING) {
                label += " • " + record.getHistoryDisciplineLabel()
                        + " • " + record.getHistoryDivisionLabel();
            }
            g2.drawString(label + ": " + record.getDisplayScore(), PADDING + 8, y);
            y += 24;
        }

        return y + 12;
    }

    private static void drawRunList(Graphics2D g2, List<PerformanceRecord> records, int y) {
        g2.setFont(new Font("Segoe UI", Font.BOLD, 16));
        g2.setColor(new Color(120, 180, 255));
        g2.drawString("Runs", PADDING, y);
        y += 28;

        g2.setFont(new Font("Segoe UI", Font.BOLD, 13));
        g2.setColor(new Color(150, 158, 172));
        g2.drawString("Date", PADDING + 8, y);
        g2.drawString("Sport", PADDING + 130, y);
        g2.drawString("Discipline", PADDING + 250, y);
        g2.drawString("Score", PADDING + 410, y);
        g2.drawString("Type", PADDING + 540, y);
        g2.drawString("Title Leg", PADDING + 640, y);
        y += 18;

        g2.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        for (PerformanceRecord record : records) {
            g2.setColor(new Color(210, 216, 228));
            g2.drawString(safe(record.getDate()), PADDING + 8, y);
            g2.drawString(record.getSportType().getDisplayName(), PADDING + 130, y);
            g2.drawString(
                    record.getSportType() == SportType.DOCK_DIVING
                            ? record.getHistoryDisciplineLabel() + " / " + record.getHistoryDivisionLabel()
                            : "—",
                    PADDING + 250,
                    y
            );
            g2.setColor(Color.WHITE);
            g2.drawString(record.getDisplayScore(), PADDING + 410, y);
            g2.setColor(record.getSessionType() == RecordSessionType.PRACTICE
                    ? new Color(170, 190, 220)
                    : new Color(130, 220, 170));
            g2.drawString(record.getSessionType().getDisplayName(), PADDING + 540, y);
            g2.setColor(record.isTitleLegEarned() ? new Color(130, 220, 170) : new Color(150, 158, 172));
            g2.drawString(record.isTitleLegEarned() ? "Yes" : "—", PADDING + 640, y);
            y += 34;
        }
    }

    private static void drawFooter(Graphics2D g2, int height) {
        g2.setColor(new Color(100, 108, 124));
        g2.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        g2.drawString("Generated by PawMetrics", PADDING, height - 24);
    }

    private static String formatScore(double score) {
        if (score == (long) score) {
            return String.valueOf((long) score);
        }
        return String.format("%.1f", score);
    }

    private static String safe(String value) {
        return value == null ? "" : value;
    }
}
