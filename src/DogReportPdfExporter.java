import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.graphics.image.LosslessFactory;
import org.apache.pdfbox.pdmodel.graphics.image.PDImageXObject;

import java.awt.Color;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.List;

/**
 * Writes a professional printable PDF report from DogReportData.
 * No Swing dependencies — layout only.
 */
public class DogReportPdfExporter {

    private static final float MARGIN = 48f;
    private static final float PAGE_WIDTH = PDRectangle.LETTER.getWidth();
    private static final float PAGE_HEIGHT = PDRectangle.LETTER.getHeight();
    private static final float CONTENT_WIDTH = PAGE_WIDTH - (MARGIN * 2);

    private static final Color ACCENT = new Color(43, 103, 246);
    private static final Color TEXT_DARK = new Color(30, 34, 45);
    private static final Color TEXT_MUTED = new Color(105, 110, 125);

    public void export(DogReportData data, File outputFile) throws IOException {
        try (PDDocument document = new PDDocument()) {
            PageWriter writer = new PageWriter(document);
            drawReport(writer, data);
            document.save(outputFile);
        }
    }

    private void drawReport(PageWriter writer, DogReportData data) throws IOException {
        drawHeader(writer, data);
        drawProfileSection(writer, data);
        drawStatsSection(writer, data);
        drawRecentRecordsSection(writer, data);
        drawAchievementsSection(writer, data);
        drawGraphSection(writer, data);
        drawFooter(writer, data);
        writer.closeStream();
    }

    private void drawHeader(PageWriter writer, DogReportData data) throws IOException {
        writer.ensureSpace(90);
        writer.writeText("PawMetrics Performance Report", 20, PDType1Font.HELVETICA_BOLD, ACCENT);
        writer.moveDown(18);
        writer.writeText("Generated " + pdfSafe(data.getGeneratedOn()), 10, PDType1Font.HELVETICA, TEXT_MUTED);
        writer.moveDown(8);
        writer.drawAccentLine();
        writer.moveDown(22);
    }

    private void drawProfileSection(PageWriter writer, DogReportData data) throws IOException {
        writer.ensureSpace(150);
        writer.writeSectionTitle("Athlete Profile");

        float sectionTop = writer.getY();
        float photoSize = 90f;

        if (data.getPhotoImage() != null) {
            writer.drawImage(data.getPhotoImage(), MARGIN, sectionTop - photoSize, photoSize, photoSize);
        } else {
            writer.drawPlaceholderBox(MARGIN, sectionTop - photoSize, photoSize, photoSize, "No Photo");
        }

        float textX = MARGIN + photoSize + 18f;
        float textY = sectionTop - 16f;

        writer.writeTextAt(data.getDogName(), textX, textY, 18, PDType1Font.HELVETICA_BOLD, TEXT_DARK);
        textY -= 22f;
        writer.writeTextAt(data.getBreed() + "  •  Age " + data.getAge(), textX, textY, 11, PDType1Font.HELVETICA, TEXT_MUTED);
        textY -= 16f;
        writer.writeTextAt("Sex: " + pdfSafe(data.getSex()) + "    Birthday: " + pdfSafe(data.getBirthday()), textX, textY, 10, PDType1Font.HELVETICA, TEXT_MUTED);
        textY -= 14f;
        writer.writeTextAt("Height: " + pdfSafe(data.getHeight()), textX, textY, 10, PDType1Font.HELVETICA, TEXT_MUTED);
        textY -= 16f;
        writer.writeWrappedText("About: " + pdfSafe(data.getAbout()), textX, textY, CONTENT_WIDTH - photoSize - 18f, 10, TEXT_MUTED, 3);

        writer.setY(sectionTop - photoSize - 18f);
    }

    private void drawStatsSection(PageWriter writer, DogReportData data) throws IOException {
        writer.moveDown(10);
        writer.writeSectionTitle("Performance Summary (" + pdfSafe(data.getScopeLabel()) + ")");

        float boxWidth = (CONTENT_WIDTH - 18f) / 4f;
        float boxHeight = 58f;
        float startX = MARGIN;
        float topY = writer.getY();

        drawStatBox(writer, startX, topY - boxHeight, boxWidth, boxHeight, "Personal Best", data.getPersonalBest(), data.getStatsSportName());
        drawStatBox(writer, startX + boxWidth + 6f, topY - boxHeight, boxWidth, boxHeight, "Average", data.getAverageScore(), data.getStatsSportName());
        drawStatBox(writer, startX + (boxWidth + 6f) * 2, topY - boxHeight, boxWidth, boxHeight, "Records", String.valueOf(data.getRecordCount()), data.getScopeLabel());
        drawStatBox(writer, startX + (boxWidth + 6f) * 3, topY - boxHeight, boxWidth, boxHeight, "Titles Earned", String.valueOf(data.getTitlesEarned()), "All Time");

        writer.setY(topY - boxHeight - 20f);
    }

    private void drawStatBox(
            PageWriter writer,
            float x,
            float y,
            float width,
            float height,
            String label,
            String value,
            String subtitle
    ) throws IOException {
        writer.drawRoundedBox(x, y, width, height, new Color(248, 249, 252), new Color(225, 228, 235));
        writer.writeTextAt(label.toUpperCase(), x + 8f, y + height - 14f, 8, PDType1Font.HELVETICA_BOLD, TEXT_MUTED);
        writer.writeTextAt(pdfSafe(value), x + 8f, y + height - 32f, 14, PDType1Font.HELVETICA_BOLD, ACCENT);
        writer.writeTextAt(pdfSafe(subtitle), x + 8f, y + 10f, 8, PDType1Font.HELVETICA, TEXT_MUTED);
    }

    private void drawRecentRecordsSection(PageWriter writer, DogReportData data) throws IOException {
        writer.writeSectionTitle("Recent Performance");

        List<DogReportData.RecordRow> records = data.getRecentRecords();
        if (records.isEmpty()) {
            writer.writeText("No performance records for this report scope.", 10, PDType1Font.HELVETICA_OBLIQUE, TEXT_MUTED);
            writer.moveDown(16);
            return;
        }

        float[] columnWidths = {70f, 95f, 70f, 120f, 117f};
        String[] headers = {"Date", "Sport", "Score", "Event", "Location"};
        writer.drawTableHeader(headers, columnWidths);
        writer.moveDown(4);

        for (DogReportData.RecordRow row : records) {
            writer.ensureSpace(18);
            writer.drawTableRow(new String[]{
                    pdfSafe(row.getDate()),
                    pdfSafe(row.getSport()),
                    pdfSafe(row.getScore()),
                    pdfSafe(row.getEvent()),
                    pdfSafe(row.getLocation())
            }, columnWidths);
            writer.moveDown(16);
        }

        writer.moveDown(8);
    }

    private void drawAchievementsSection(PageWriter writer, DogReportData data) throws IOException {
        writer.writeSectionTitle("Achievements & Titles");

        List<DogReportData.AchievementRow> achievements = data.getAchievements();
        if (achievements.isEmpty()) {
            writer.writeText("No achievements earned yet.", 10, PDType1Font.HELVETICA_OBLIQUE, TEXT_MUTED);
            writer.moveDown(16);
            return;
        }

        for (DogReportData.AchievementRow row : achievements) {
            writer.ensureSpace(42);
            writer.writeText(pdfSafe(row.getTitle()) + "  (" + pdfSafe(row.getTierName()) + ")", 11, PDType1Font.HELVETICA_BOLD, TEXT_DARK);
            writer.moveDown(13);
            writer.writeWrappedText(pdfSafe(row.getDescription()), MARGIN, writer.getY(), CONTENT_WIDTH, 10, TEXT_MUTED, 2);
            writer.moveDown(12);
            writer.writeText("Earned " + pdfSafe(row.getDateEarned()), 9, PDType1Font.HELVETICA, ACCENT);
            writer.moveDown(16);
        }
    }

    private void drawGraphSection(PageWriter writer, DogReportData data) throws IOException {
        writer.ensureSpace(300);
        writer.writeSectionTitle(pdfSafe(data.getGraphCaption()));

        BufferedImage graphImage = data.getGraphImage();
        if (graphImage != null) {
            float graphWidth = CONTENT_WIDTH;
            float graphHeight = 220f;
            writer.drawImage(graphImage, MARGIN, writer.getY() - graphHeight, graphWidth, graphHeight);
            writer.setY(writer.getY() - graphHeight - 12f);
        }
    }

    private void drawFooter(PageWriter writer, DogReportData data) throws IOException {
        writer.ensureSpace(30);
        writer.drawAccentLine();
        writer.moveDown(12);
        writer.writeText("Generated by PawMetrics  •  " + pdfSafe(data.getDogName()) + "  •  " + pdfSafe(data.getScopeLabel()), 9, PDType1Font.HELVETICA, TEXT_MUTED);
    }

    private String pdfSafe(String text) {
        if (text == null) {
            return "";
        }
        return text.replace("—", "-").replace("•", "-");
    }

    private class PageWriter {
        private final PDDocument document;
        private PDPage page;
        private PDPageContentStream stream;
        private float y = PAGE_HEIGHT - MARGIN;

        PageWriter(PDDocument document) throws IOException {
            this.document = document;
            newPage();
        }

        void newPage() throws IOException {
            closeStream();
            page = new PDPage(PDRectangle.LETTER);
            document.addPage(page);
            stream = new PDPageContentStream(document, page);
            y = PAGE_HEIGHT - MARGIN;
        }

        void closeStream() throws IOException {
            if (stream != null) {
                stream.close();
                stream = null;
            }
        }

        float getY() {
            return y;
        }

        void setY(float newY) {
            y = newY;
        }

        void moveDown(float amount) {
            y -= amount;
        }

        void ensureSpace(float requiredHeight) throws IOException {
            if (y - requiredHeight < MARGIN) {
                newPage();
            }
        }

        void writeSectionTitle(String title) throws IOException {
            ensureSpace(28);
            writeText(title, 13, PDType1Font.HELVETICA_BOLD, TEXT_DARK);
            moveDown(8);
            drawAccentLine();
            moveDown(16);
        }

        void drawAccentLine() throws IOException {
            stream.setStrokingColor(
                    ACCENT.getRed() / 255f,
                    ACCENT.getGreen() / 255f,
                    ACCENT.getBlue() / 255f
            );
            stream.setLineWidth(1.2f);
            stream.moveTo(MARGIN, y);
            stream.lineTo(PAGE_WIDTH - MARGIN, y);
            stream.stroke();
            moveDown(4);
        }

        void writeText(String text, float fontSize, PDType1Font font, Color color) throws IOException {
            writeTextAt(pdfSafe(text), MARGIN, y, fontSize, font, color);
            moveDown(fontSize + 4);
        }

        void writeTextAt(String text, float x, float yPos, float fontSize, PDType1Font font, Color color) throws IOException {
            stream.beginText();
            stream.setFont(font, fontSize);
            stream.setNonStrokingColor(color.getRed() / 255f, color.getGreen() / 255f, color.getBlue() / 255f);
            stream.newLineAtOffset(x, yPos);
            stream.showText(truncate(text, 90));
            stream.endText();
        }

        void writeWrappedText(String text, float x, float startY, float maxWidth, float fontSize, Color color, int maxLines) throws IOException {
            String[] words = pdfSafe(text).split("\\s+");
            StringBuilder line = new StringBuilder();
            float lineY = startY;
            int lines = 0;

            for (String word : words) {
                String candidate = line.length() == 0 ? word : line + " " + word;
                if (candidate.length() > 70 && line.length() > 0) {
                    writeTextAt(line.toString(), x, lineY, fontSize, PDType1Font.HELVETICA, color);
                    lines++;
                    lineY -= fontSize + 3f;
                    line = new StringBuilder(word);
                    if (lines >= maxLines) {
                        return;
                    }
                } else {
                    line = new StringBuilder(candidate);
                }
            }

            if (line.length() > 0 && lines < maxLines) {
                writeTextAt(line.toString(), x, lineY, fontSize, PDType1Font.HELVETICA, color);
            }
        }

        void drawTableHeader(String[] headers, float[] widths) throws IOException {
            float x = MARGIN;
            stream.setNonStrokingColor(0.95f, 0.96f, 0.98f);
            stream.addRect(MARGIN, y - 14f, CONTENT_WIDTH, 18f);
            stream.fill();

            for (int i = 0; i < headers.length; i++) {
                writeTextAt(headers[i], x + 4f, y - 2f, 9, PDType1Font.HELVETICA_BOLD, TEXT_DARK);
                x += widths[i];
            }
            moveDown(18);
        }

        void drawTableRow(String[] values, float[] widths) throws IOException {
            float x = MARGIN;
            for (int i = 0; i < values.length; i++) {
                writeTextAt(truncate(values[i], 24), x + 4f, y, 9, PDType1Font.HELVETICA, TEXT_MUTED);
                x += widths[i];
            }
        }

        void drawImage(BufferedImage image, float x, float yPos, float width, float height) throws IOException {
            PDImageXObject pdImage = LosslessFactory.createFromImage(document, image);
            stream.drawImage(pdImage, x, yPos, width, height);
        }

        void drawPlaceholderBox(float x, float yPos, float width, float height, String label) throws IOException {
            drawRoundedBox(x, yPos, width, height, new Color(245, 247, 250), new Color(210, 214, 222));
            writeTextAt(label, x + 18f, yPos + height / 2f, 10, PDType1Font.HELVETICA, TEXT_MUTED);
        }

        void drawRoundedBox(float x, float yPos, float width, float height, Color fill, Color border) throws IOException {
            stream.setNonStrokingColor(fill.getRed() / 255f, fill.getGreen() / 255f, fill.getBlue() / 255f);
            stream.addRect(x, yPos, width, height);
            stream.fill();

            stream.setStrokingColor(border.getRed() / 255f, border.getGreen() / 255f, border.getBlue() / 255f);
            stream.setLineWidth(0.8f);
            stream.addRect(x, yPos, width, height);
            stream.stroke();
        }

        private String truncate(String text, int maxLength) {
            if (text == null) {
                return "";
            }
            if (text.length() <= maxLength) {
                return text;
            }
            return text.substring(0, Math.max(0, maxLength - 3)) + "...";
        }
    }
}
