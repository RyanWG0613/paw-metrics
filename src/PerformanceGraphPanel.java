import javax.swing.*;
import java.awt.*;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Renders a simple performance-over-time chart for a dog.
 *
 * - Uses Swing Graphics2D (no external chart library)
 * - Supports filtering by SportType
 * - Handles empty states gracefully
 *
 * Beginner-friendly: keep responsibilities split into small methods.
 */
public class PerformanceGraphPanel extends JPanel {

    private Dog dog;
    private SportType selectedSport;
    private Integer selectedSeason; // null = all seasons
    private DockDiscipline selectedDockDiscipline = DockDiscipline.DISTANCE;

    private final Font axisFont = Theme.FONT_UI_13;
    private final Color axisLabelColor = Theme.CHART_LABEL;

    private final Color plotBgTop = Theme.CHART_PLOT_TOP;
    private final Color plotBgBottom = Theme.CHART_PLOT_BOTTOM;
    private final Color plotBorder = Theme.CHART_BORDER;
    private final Color gridLine = Theme.CHART_GRID;
    private final Color axisLine = Theme.CHART_AXIS;
    private final Color accent = Theme.ACCENT;
    private final Color areaFill = Theme.CHART_AREA_FILL;

    private static final int CHART_INSET = 2;
    private static final int Y_LABEL_GAP = 8;
    private static final int Y_TICK_COUNT = 2;

    public PerformanceGraphPanel(Dog dog) {
        this.dog = dog;
        this.selectedSport = RecordFilterUtil.getSportWithMostRecords(dog);
        this.selectedSeason = null;
        setOpaque(false);
        // Padding keeps axis labels inside the panel so they are not clipped by edges
        setBorder(BorderFactory.createEmptyBorder(8, 6, 10, 8));
    }

    public void setDog(Dog dog) {
        this.dog = dog;
        repaint();
    }

    /**
     * @param selectedSport the sport to chart; when null, defaults to the sport with the most records
     */
    public void setSportFilter(SportType selectedSport) {
        this.selectedSport = selectedSport != null ? selectedSport : RecordFilterUtil.getSportWithMostRecords(dog);
        repaint();
    }

    /**
     * @param selectedSeason null means "All seasons"
     */
    public void setSeasonFilter(Integer selectedSeason) {
        this.selectedSeason = selectedSeason;
        repaint();
    }

    /**
     * @param selectedDockDiscipline dock discipline to chart; defaults to Distance Jump when null
     */
    public void setDockDisciplineFilter(DockDiscipline selectedDockDiscipline) {
        this.selectedDockDiscipline = selectedDockDiscipline != null
                ? selectedDockDiscipline
                : DockDiscipline.DISTANCE;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        Rectangle bounds = getChartBounds();
        List<PerformanceRecord> records = getFilteredSortedRecords();

        double yMin = 0;
        double yMax = 1;
        ChartLayout layout;

        if (records.isEmpty()) {
            layout = computeChartLayout(g2, bounds, yMin, yMax);
            drawPlotBackground(g2, layout.plot);
            drawEmptyState(g2, layout.plot);
            g2.dispose();
            return;
        }

        double[] yRange = getScoreRange(records);
        yMin = yRange[0];
        yMax = yRange[1];
        layout = computeChartLayout(g2, bounds, yMin, yMax);

        drawPlotBackground(g2, layout.plot);
        drawGridAndAxes(g2, layout, records, yMin, yMax);
        drawSeries(g2, layout.plot, records, yMin, yMax);
        drawLegend(g2, layout.plot);

        g2.dispose();
    }

    private Rectangle getChartBounds() {
        Insets insets = getInsets();
        return new Rectangle(
                insets.left,
                insets.top,
                Math.max(0, getWidth() - insets.left - insets.right),
                Math.max(0, getHeight() - insets.top - insets.bottom)
        );
    }

    private static class ChartLayout {
        final Rectangle bounds;
        final Rectangle plot;
        final int yGutter;
        final int xGutter;

        ChartLayout(Rectangle bounds, Rectangle plot, int yGutter, int xGutter) {
            this.bounds = bounds;
            this.plot = plot;
            this.yGutter = yGutter;
            this.xGutter = xGutter;
        }
    }

    private ChartLayout computeChartLayout(Graphics2D g2, Rectangle bounds, double yMin, double yMax) {
        g2.setFont(axisFont);
        FontMetrics fm = g2.getFontMetrics();

        int xGutter = fm.getHeight() + 10;

        int maxLabelWidth = 0;
        for (int i = 0; i <= Y_TICK_COUNT; i++) {
            double t = (double) i / Y_TICK_COUNT;
            double val = yMin + t * (yMax - yMin);
            maxLabelWidth = Math.max(maxLabelWidth, fm.stringWidth(formatYAxisLabel(val)));
        }

        int yGutter = maxLabelWidth + Y_LABEL_GAP + CHART_INSET;

        int plotX = bounds.x + yGutter;
        int plotY = bounds.y + CHART_INSET;
        int plotW = Math.max(0, bounds.width - yGutter - CHART_INSET);
        int plotH = Math.max(0, bounds.height - xGutter - (CHART_INSET * 2));

        Rectangle plot = new Rectangle(plotX, plotY, plotW, plotH);
        return new ChartLayout(bounds, plot, yGutter, xGutter);
    }

    private void drawPlotBackground(Graphics2D g2, Rectangle plot) {
        Graphics2D gg = g2;
        gg.setPaint(new GradientPaint(
                plot.x,
                plot.y,
                plotBgTop,
                plot.x,
                plot.y + plot.height,
                plotBgBottom
        ));
        gg.fillRoundRect(plot.x, plot.y, plot.width, plot.height, 16, 16);

        gg.setColor(plotBorder);
        gg.drawRoundRect(plot.x, plot.y, plot.width, plot.height, 16, 16);
    }

    private List<PerformanceRecord> getFilteredSortedRecords() {
        if (dog == null) return new ArrayList<>();

        SportType sport = selectedSport != null ? selectedSport : RecordFilterUtil.getSportWithMostRecords(dog);
        ArrayList<PerformanceRecord> filtered = new ArrayList<>();
        for (PerformanceRecord record : dog.getListOfRecords()) {
            if (record.getSportType() != sport) {
                continue;
            }
            if (selectedSeason != null && RecordFilterUtil.extractYear(record.getDate()) != selectedSeason) {
                continue;
            }
            if (sport == SportType.DOCK_DIVING) {
                DockDiscipline discipline = effectiveDockDiscipline();
                if (!DockStatsService.matchesDiscipline(record, discipline)) {
                    continue;
                }
            }
            filtered.add(record);
        }

        filtered.sort(Comparator.comparing(PerformanceRecord::getDate));
        return filtered;
    }

    private double[] getScoreRange(List<PerformanceRecord> records) {
        double min = Double.POSITIVE_INFINITY;
        double max = Double.NEGATIVE_INFINITY;

        for (PerformanceRecord r : records) {
            min = Math.min(min, r.getScore());
            max = Math.max(max, r.getScore());
        }

        if (min == Double.POSITIVE_INFINITY || max == Double.NEGATIVE_INFINITY) {
            return new double[] {0, 1};
        }

        if (min == max) {
            // Avoid divide-by-zero in a single-point/flat case
            return new double[] {min - 1, max + 1};
        }

        double range = max - min;
        double padding = range * 0.15;
        return new double[] {min - padding, max + padding};
    }

    private void drawEmptyState(Graphics2D g2, Rectangle plot) {
        String title = "Ready to chart progress";
        String subtitle;
        SportType sport = selectedSport != null ? selectedSport : RecordFilterUtil.getSportWithMostRecords(dog);
        if (sport == SportType.DOCK_DIVING) {
            DockDiscipline discipline = effectiveDockDiscipline();
            subtitle = EmptyStateCopy.NO_GRAPH_DATA;
        } else {
            subtitle = EmptyStateCopy.NO_GRAPH_DATA;
        }

        g2.setFont(axisFont);
        g2.setColor(Theme.TEXT_DARK);
        FontMetrics fm1 = g2.getFontMetrics();
        int t1w = fm1.stringWidth(title);

        g2.setColor(Theme.TEXT_SUBTLE);
        FontMetrics fm2 = g2.getFontMetrics();
        int t2w = fm2.stringWidth(subtitle);

        int totalH = fm1.getHeight() + fm2.getHeight();
        int startY = plot.y + (plot.height - totalH) / 2 + fm1.getAscent();

        g2.drawString(title, plot.x + (plot.width - t1w) / 2, startY);
        g2.drawString(subtitle, plot.x + (plot.width - t2w) / 2, startY + fm1.getHeight());
    }

    private void drawGridAndAxes(Graphics2D g2, ChartLayout layout, List<PerformanceRecord> records, double yMin, double yMax) {
        Rectangle plot = layout.plot;
        Rectangle bounds = layout.bounds;

        int left = plot.x;
        int right = plot.x + plot.width;
        int top = plot.y;
        int bottom = plot.y + plot.height;

        g2.setFont(axisFont);
        FontMetrics fm = g2.getFontMetrics();

        int yTicks = Y_TICK_COUNT;
        for (int i = 0; i <= yTicks; i++) {
            double t = (double) i / yTicks;
            int y = (int) Math.round(bottom - t * (bottom - top));
            g2.setColor(gridLine);
            g2.draw(new Line2D.Double(left, y, right, y));

            double val = yMin + t * (yMax - yMin);
            String label = formatYAxisLabel(val);

            g2.setColor(axisLabelColor);
            int labelY = clampYLabelBaseline(fm, y, top, bottom);
            int labelX = plot.x - Y_LABEL_GAP - fm.stringWidth(label);
            labelX = Math.max(bounds.x, labelX);
            g2.drawString(label, labelX, labelY);
        }

        g2.setColor(axisLine);
        g2.draw(new Line2D.Double(left, bottom, right, bottom));
        g2.draw(new Line2D.Double(left, top, left, bottom));

        int count = records.size();
        int[] indices = new int[] {0, count / 2, count - 1};
        int labelY = bottom + fm.getAscent() + 4;

        for (int idx : indices) {
            if (idx < 0 || idx >= count) {
                continue;
            }

            int x = indexToX(plot, idx, count);
            PerformanceRecord r = records.get(idx);

            g2.setColor(axisLine);
            g2.draw(new Line2D.Double(x, bottom, x, bottom + 4));

            g2.setColor(axisLabelColor);
            String dateLabel = formatDateShort(r.getDate());
            int labelX = clampXLabelPosition(fm, dateLabel, x, bounds.x, bounds.x + bounds.width);
            g2.drawString(dateLabel, labelX, labelY);
        }
    }

    private int clampYLabelBaseline(FontMetrics fm, int gridY, int plotTop, int plotBottom) {
        int labelY = gridY + (fm.getAscent() / 2) - 1;
        int minY = plotTop + fm.getAscent();
        int maxY = plotBottom - fm.getDescent();
        return Math.max(minY, Math.min(maxY, labelY));
    }

    private int clampXLabelPosition(FontMetrics fm, String label, int centerX, int minX, int maxX) {
        int width = fm.stringWidth(label);
        int x = centerX - width / 2;
        if (x < minX) {
            x = minX;
        }
        if (x + width > maxX) {
            x = maxX - width;
        }
        return x;
    }

    private void drawSeries(Graphics2D g2, Rectangle plot, List<PerformanceRecord> records, double yMin, double yMax) {
        int count = records.size();
        boolean[] personalBests = computePersonalBestFlags(records);
        int overallBestIndex = findOverallBestIndex(records);

        if (count < 2) {
            PerformanceRecord r = records.get(0);
            int x = indexToX(plot, 0, count);
            int y = scoreToY(plot, r.getScore(), yMin, yMax);
            drawPoint(g2, x, y, true, true, true);
            return;
        }

        // Area fill under the line (subtle)
        Path2D area = new Path2D.Double();
        for (int i = 0; i < count; i++) {
            PerformanceRecord r = records.get(i);
            int x = indexToX(plot, i, count);
            int y = scoreToY(plot, r.getScore(), yMin, yMax);
            if (i == 0) {
                area.moveTo(x, y);
            } else {
                area.lineTo(x, y);
            }
        }
        area.lineTo(indexToX(plot, count - 1, count), plot.y + plot.height);
        area.lineTo(indexToX(plot, 0, count), plot.y + plot.height);
        area.closePath();

        g2.setColor(areaFill);
        g2.fill(area);

        // Line
        g2.setStroke(new BasicStroke(2.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.setColor(accent);

        Path2D line = new Path2D.Double();
        for (int i = 0; i < count; i++) {
            PerformanceRecord r = records.get(i);
            int x = indexToX(plot, i, count);
            int y = scoreToY(plot, r.getScore(), yMin, yMax);
            if (i == 0) line.moveTo(x, y);
            else line.lineTo(x, y);
        }
        g2.draw(line);

        // Points
        for (int i = 0; i < count; i++) {
            PerformanceRecord r = records.get(i);
            int x = indexToX(plot, i, count);
            int y = scoreToY(plot, r.getScore(), yMin, yMax);
            boolean isOverallBest = i == overallBestIndex;
            drawPoint(g2, x, y, i == count - 1, personalBests[i], isOverallBest);
            drawSpecialMarker(g2, x, y, r);
        }
    }

    private void drawSpecialMarker(Graphics2D g2, int x, int y, PerformanceRecord record) {
        if (record.isTitleLegEarned()) {
            g2.setColor(new Color(220, 170, 30));
            int size = 7;
            g2.fillPolygon(
                    new int[] {x, x - size, x + size},
                    new int[] {y - 14, y - 4, y - 4},
                    3
            );
        } else if (record.getSessionType() == RecordSessionType.COMPETITION) {
            g2.setColor(new Color(43, 103, 246, 120));
            g2.setStroke(new BasicStroke(1.6f));
            g2.drawRect(x - 5, y - 13, 10, 10);
        }
    }

    private void drawLegend(Graphics2D g2, Rectangle plot) {
        int x = plot.x + plot.width - 168;
        int y = plot.y + 8;
        g2.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        g2.setColor(Theme.TEXT_SUBTLE);

        drawLegendItem(g2, x, y, new Color(220, 170, 30), "PB", false);
        drawLegendItem(g2, x + 52, y, new Color(220, 170, 30), "Title", true);
        drawLegendItem(g2, x + 104, y, new Color(43, 103, 246), "Event", false, true);
    }

    private void drawLegendItem(Graphics2D g2, int x, int y, Color color, String label, boolean triangle) {
        drawLegendItem(g2, x, y, color, label, triangle, false);
    }

    private void drawLegendItem(
            Graphics2D g2,
            int x,
            int y,
            Color color,
            String label,
            boolean triangle,
            boolean square
    ) {
        if (triangle) {
            g2.setColor(color);
            g2.fillPolygon(new int[] {x + 4, x, x + 8}, new int[] {y + 2, y + 8, y + 8}, 3);
        } else if (square) {
            g2.setColor(color);
            g2.drawRect(x, y + 2, 8, 8);
        } else {
            g2.setColor(color);
            g2.fillOval(x, y + 3, 7, 7);
        }
        g2.setColor(Theme.TEXT_SUBTLE);
        g2.drawString(label, x + 12, y + 10);
    }

    private boolean[] computePersonalBestFlags(List<PerformanceRecord> records) {
        boolean[] flags = new boolean[records.size()];
        SportType sport = selectedSport != null ? selectedSport : RecordFilterUtil.getSportWithMostRecords(dog);
        PerformanceRecord bestSoFar = null;

        for (int i = 0; i < records.size(); i++) {
            PerformanceRecord candidate = records.get(i);
            if (bestSoFar == null || isBetterScore(sport, candidate, bestSoFar)) {
                flags[i] = true;
                bestSoFar = candidate;
            }
        }
        return flags;
    }

    private int findOverallBestIndex(List<PerformanceRecord> records) {
        SportType sport = selectedSport != null ? selectedSport : RecordFilterUtil.getSportWithMostRecords(dog);
        int bestIndex = 0;
        PerformanceRecord best = records.get(0);

        for (int i = 1; i < records.size(); i++) {
            if (isBetterScore(sport, records.get(i), best)) {
                best = records.get(i);
                bestIndex = i;
            }
        }
        return bestIndex;
    }

    private boolean isBetterScore(SportType sport, PerformanceRecord candidate, PerformanceRecord currentBest) {
        if (sport == SportType.DOCK_DIVING) {
            DockDiscipline discipline = effectiveDockDiscipline();
            if (discipline.isHigherIsBetter()) {
                return candidate.getScore() > currentBest.getScore();
            }
            return candidate.getScore() < currentBest.getScore();
        }
        if (sport.isHigherIsBetter()) {
            return candidate.getScore() > currentBest.getScore();
        }
        return candidate.getScore() < currentBest.getScore();
    }

    private void drawPoint(Graphics2D g2, int x, int y, boolean emphasize, boolean personalBest, boolean overallBest) {
        int radius = overallBest ? 8 : (personalBest ? 7 : (emphasize ? 6 : 4));
        Color ringColor = overallBest
                ? new Color(220, 170, 30)
                : (personalBest ? new Color(36, 138, 96) : accent);

        g2.setColor(new Color(ringColor.getRed(), ringColor.getGreen(), ringColor.getBlue(), 40));
        g2.fillOval(x - radius / 2 + 1, y - radius / 2 + 2, radius + 2, radius + 2);

        g2.setColor(Color.WHITE);
        g2.fillOval(x - radius / 2, y - radius / 2, radius, radius);

        g2.setColor(ringColor);
        g2.setStroke(new BasicStroke(overallBest ? 2.6f : (personalBest ? 2.2f : (emphasize ? 2.0f : 1.8f))));
        g2.drawOval(x - radius / 2, y - radius / 2, radius, radius);

        if (overallBest) {
            g2.setFont(new Font("Segoe UI", Font.BOLD, 9));
            g2.setColor(new Color(170, 120, 10));
            g2.drawString("PB", x + radius / 2 + 3, y - radius / 2);
        }
    }

    private void drawPoint(Graphics2D g2, int x, int y, boolean emphasize) {
        drawPoint(g2, x, y, emphasize, false, false);
    }

    private int indexToX(Rectangle plot, int index, int count) {
        if (count <= 1) return plot.x + plot.width / 2;
        double step = (double) plot.width / (count - 1);
        return (int) Math.round(plot.x + index * step);
    }

    private int scoreToY(Rectangle plot, double score, double yMin, double yMax) {
        double t = (score - yMin) / (yMax - yMin);
        t = Math.max(0, Math.min(1, t));
        double y = plot.y + plot.height - t * plot.height;
        return (int) Math.round(y);
    }

    private String formatDateShort(String date) {
        if (date == null) return "";
        String d = date.trim();
        if (d.length() >= 10 && d.contains("-")) {
            // "YYYY-MM-DD" -> "MM-DD"
            return d.substring(5, 10);
        }
        return d;
    }

    private String formatYAxisLabel(double value) {
        String unit = getChartUnit();
        if ("ft".equals(unit) || "feet".equals(unit)) {
            return DockScoreFormatter.formatFeetInches(value);
        }
        return formatNumber(value) + " " + formatUnitSuffix(unit);
    }

    private String getChartUnit() {
        SportType sport = selectedSport != null ? selectedSport : RecordFilterUtil.getSportWithMostRecords(dog);
        if (sport == SportType.DOCK_DIVING) {
            return effectiveDockDiscipline().getUnit();
        }
        return sport.getUnit();
    }

    private DockDiscipline effectiveDockDiscipline() {
        return selectedDockDiscipline != null ? selectedDockDiscipline : DockDiscipline.DISTANCE;
    }

    private String formatUnitSuffix(String unit) {
        if (unit == null || unit.isBlank()) {
            return "";
        }

        return switch (unit) {
            case "sec", "seconds" -> "s";
            case "mph" -> "mph";
            case "points" -> "pts";
            case "ft", "feet" -> "ft";
            default -> unit;
        };
    }

    private String formatNumber(double v) {
        // Keep labels clean: integer when possible, otherwise 1-2 decimals.
        if (Math.abs(v - Math.round(v)) < 0.00001) {
            return String.valueOf((int) Math.round(v));
        }

        double abs = Math.abs(v);
        if (abs >= 100) return String.format("%.0f", v);
        if (abs >= 10) return String.format("%.1f", v);
        return String.format("%.2f", v);
    }
}

