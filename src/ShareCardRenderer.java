import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;

/**
 * Renders a shareable PNG performance card for social sharing.
 */
public final class ShareCardRenderer {

    private static final int WIDTH = 900;
    private static final int HEIGHT = 1120;

    private ShareCardRenderer() {}

    public static BufferedImage render(Dog dog) {
        BufferedImage card = new BufferedImage(WIDTH, HEIGHT, BufferedImage.TYPE_INT_RGB);
        Graphics2D g2 = card.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        drawBackground(g2);
        drawHeader(g2);
        drawPhoto(g2, dog);
        drawDogInfo(g2, dog);
        drawStats(g2, dog);
        drawAchievements(g2, dog);
        drawFooter(g2);

        g2.dispose();
        return card;
    }

    private static void drawBackground(Graphics2D g2) {
        GradientPaint gradient = new GradientPaint(
                0, 0, new Color(14, 22, 38),
                0, HEIGHT, new Color(8, 12, 24)
        );
        g2.setPaint(gradient);
        g2.fillRect(0, 0, WIDTH, HEIGHT);
    }

    private static void drawHeader(Graphics2D g2) {
        g2.setColor(new Color(43, 103, 246));
        g2.fillRoundRect(48, 42, 6, 34, 6, 6);

        g2.setFont(new Font("Segoe UI", Font.BOLD, 28));
        g2.setColor(Color.WHITE);
        g2.drawString("PawMetrics", 64, 68);

        g2.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        g2.setColor(new Color(170, 178, 192));
        g2.drawString("Athlete Performance Card", 64, 92);
    }

    private static void drawPhoto(Graphics2D g2, Dog dog) {
        int photoSize = 220;
        int x = (WIDTH - photoSize) / 2;
        int y = 130;

        BufferedImage photo = ReportImageLoader.loadDogPhoto(dog, photoSize);
        if (photo != null) {
            g2.setColor(new Color(43, 103, 246, 60));
            g2.fillRoundRect(x - 6, y - 6, photoSize + 12, photoSize + 12, 36, 36);
            g2.drawImage(photo, x, y, photoSize, photoSize, null);
        } else {
            g2.setColor(new Color(30, 38, 58));
            g2.fillRoundRect(x, y, photoSize, photoSize, 32, 32);
            g2.setColor(new Color(120, 128, 145));
            g2.setFont(new Font("Segoe UI", Font.PLAIN, 18));
            g2.drawString("No Photo", x + 68, y + 118);
        }
    }

    private static void drawDogInfo(Graphics2D g2, Dog dog) {
        int y = 390;

        g2.setFont(new Font("Segoe UI", Font.BOLD, 42));
        g2.setColor(Color.WHITE);
        drawCenteredString(g2, dog.getDogName(), y);

        int lineY = y + 30;
        TitleHighlightHelper.FeaturedTitle featuredTitle = TitleHighlightHelper.getFeaturedTitle(dog);
        if (featuredTitle != null) {
            g2.setFont(new Font("Segoe UI", Font.BOLD, 20));
            g2.setColor(new Color(228, 188, 72));
            drawCenteredString(g2, featuredTitle.getTitleName(), lineY);
            lineY += 26;
        }
        if (hasText(dog.getRegisteredName())) {
            g2.setFont(new Font("Segoe UI", Font.PLAIN, 18));
            g2.setColor(new Color(190, 198, 212));
            drawCenteredString(g2, dog.getRegisteredNameDisplay(), lineY);
            lineY += 24;
        }
        if (hasText(dog.getTeamName())) {
            g2.setFont(new Font("Segoe UI", Font.ITALIC, 16));
            g2.setColor(new Color(170, 178, 192));
            drawCenteredString(g2, dog.getTeamName(), lineY);
            lineY += 22;
        }

        g2.setFont(new Font("Segoe UI", Font.PLAIN, 20));
        g2.setColor(new Color(170, 178, 192));
        drawCenteredString(g2, dog.getBreed() + "  \u2022  Age " + dog.getAge(), lineY + 8);
    }

    private static boolean hasText(String value) {
        return value != null && !value.trim().isEmpty();
    }

    private static void drawStats(Graphics2D g2, Dog dog) {
        StatsCalculator calculator = new StatsCalculator();
        PerformanceRecord bestDock = DockStatsService.getBestRecord(dog, DockDiscipline.DISTANCE);
        String bestText = bestDock == null ? "--" : DockScoreFormatter.formatRecordScore(bestDock);
        int records = calculator.getTotalRecords(dog);
        int titles = dog.getAchievementCount();

        int boxWidth = 240;
        int boxHeight = 92;
        int gap = 24;
        int totalWidth = boxWidth * 3 + gap * 2;
        int startX = (WIDTH - totalWidth) / 2;
        int y = 470;

        drawStatBox(g2, startX, y, boxWidth, boxHeight, "Personal Best", bestText, "Distance Jump");
        drawStatBox(g2, startX + boxWidth + gap, y, boxWidth, boxHeight, "Total Records", String.valueOf(records), "All Sports");
        drawStatBox(g2, startX + (boxWidth + gap) * 2, y, boxWidth, boxHeight, "Titles Earned", String.valueOf(titles), "Achievements");
    }

    private static void drawStatBox(
            Graphics2D g2,
            int x,
            int y,
            int width,
            int height,
            String label,
            String value,
            String subtitle
    ) {
        g2.setColor(new Color(255, 255, 255, 18));
        g2.fillRoundRect(x, y, width, height, 22, 22);
        g2.setColor(new Color(255, 255, 255, 40));
        g2.drawRoundRect(x, y, width, height, 22, 22);

        g2.setFont(new Font("Segoe UI", Font.BOLD, 12));
        g2.setColor(new Color(170, 178, 192));
        g2.drawString(label.toUpperCase(), x + 18, y + 24);

        g2.setFont(new Font("Segoe UI", Font.BOLD, 28));
        g2.setColor(new Color(43, 103, 246));
        g2.drawString(value, x + 18, y + 58);

        g2.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        g2.setColor(new Color(140, 148, 165));
        g2.drawString(subtitle, x + 18, y + 78);
    }

    private static void drawAchievements(Graphics2D g2, Dog dog) {
        int y = 610;

        g2.setFont(new Font("Segoe UI", Font.BOLD, 22));
        g2.setColor(Color.WHITE);
        g2.drawString("Highlights", 72, y);

        g2.setColor(new Color(43, 103, 246));
        g2.fillRoundRect(72, y + 12, 110, 4, 4, 4);

        List<String> highlights = buildHighlights(dog);
        int itemY = y + 42;

        if (highlights.isEmpty()) {
            g2.setFont(new Font("Segoe UI", Font.ITALIC, 16));
            g2.setColor(new Color(150, 158, 175));
            g2.drawString(EmptyStateCopy.NO_ACHIEVEMENTS, 72, itemY + 10);
            return;
        }

        g2.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        g2.setColor(new Color(220, 225, 235));
        for (String highlight : highlights) {
            g2.setColor(new Color(43, 103, 246));
            g2.fillOval(72, itemY - 10, 8, 8);
            g2.setColor(new Color(220, 225, 235));
            g2.drawString(highlight, 92, itemY);
            itemY += 34;
        }
    }

    private static List<String> buildHighlights(Dog dog) {
        List<String> highlights = new ArrayList<>();

        Achievement favoriteOne = dog.getFavoriteAchievement(0);
        Achievement favoriteTwo = dog.getFavoriteAchievement(1);

        if (favoriteOne != null) {
            highlights.add(favoriteOne.getTitle());
        }
        if (favoriteTwo != null) {
            highlights.add(favoriteTwo.getTitle());
        }

        if (highlights.size() < 2) {
            for (Achievement achievement : dog.getListOfAchievements()) {
                if (highlights.size() >= 3) {
                    break;
                }
                if (!highlights.contains(achievement.getTitle())) {
                    highlights.add(achievement.getTitle());
                }
            }
        }

        return highlights.subList(0, Math.min(3, highlights.size()));
    }

    private static void drawFooter(Graphics2D g2) {
        g2.setColor(new Color(255, 255, 255, 30));
        g2.drawLine(72, HEIGHT - 90, WIDTH - 72, HEIGHT - 90);

        g2.setFont(new Font("Segoe UI", Font.BOLD, 16));
        g2.setColor(new Color(170, 178, 192));
        drawCenteredString(g2, "Tracked with PawMetrics", HEIGHT - 58);

        g2.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        g2.setColor(new Color(120, 128, 145));
        drawCenteredString(g2, "Share your dog's progress with trainers, friends, and clubs.", HEIGHT - 34);
    }

    private static void drawCenteredString(Graphics2D g2, String text, int y) {
        FontMetrics metrics = g2.getFontMetrics();
        int x = (WIDTH - metrics.stringWidth(text)) / 2;
        g2.drawString(text, x, y);
    }

    private static String formatScore(double score) {
        if (score == (long) score) {
            return String.valueOf((long) score);
        }
        return String.format("%.1f", score);
    }
}
