import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

/**
 * Dashboard shortcut for updating a dog's profile photo on click.
 */
public class ProfilePhotoPickerPanel extends JPanel {

    private static final int PHOTO_SIZE = PremiumDogHeaderPanel.PHOTO_SIZE;
    private static final int CORNER_RADIUS = PHOTO_SIZE / 2;
    private static final int HOVER_TEXT_PADDING = 14;

    private final Dog dog;
    private final Runnable onPhotoChanged;

    private JLabel photoLabel;
    private boolean hoverHintVisible;

    private final MouseAdapter photoInteraction = new MouseAdapter() {
        @Override
        public void mouseEntered(MouseEvent e) {
            setHoverHintVisible(true);
        }

        @Override
        public void mouseExited(MouseEvent e) {
            Point pointOnPanel = SwingUtilities.convertPoint(
                    e.getComponent(),
                    e.getPoint(),
                    ProfilePhotoPickerPanel.this
            );
            if (!contains(pointOnPanel)) {
                setHoverHintVisible(false);
            }
        }

        @Override
        public void mouseClicked(MouseEvent e) {
            chooseNewPhoto();
        }
    };

    private static final int GLOW_PADDING = 5;

    public ProfilePhotoPickerPanel(Dog dog, Runnable onPhotoChanged) {
        this.dog = dog;
        this.onPhotoChanged = onPhotoChanged;

        setOpaque(false);
        setLayout(new BorderLayout());
        int frameSize = PremiumDogHeaderPanel.PHOTO_FRAME_SIZE;
        setPreferredSize(new Dimension(frameSize, frameSize));
        setMaximumSize(new Dimension(frameSize, frameSize));
        setMinimumSize(new Dimension(frameSize, frameSize));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        rebuildPhotoDisplay();
        addMouseListener(photoInteraction);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int frame = Math.min(getWidth(), getHeight());
        int photoX = GLOW_PADDING;
        int photoY = GLOW_PADDING;
        int photoSize = frame - (GLOW_PADDING * 2);
        int arc = photoSize;

        g2.setColor(new Color(43, 103, 246, 34));
        g2.fillRoundRect(photoX - 2, photoY - 2, photoSize + 4, photoSize + 4, arc + 4, arc + 4);

        g2.setColor(new Color(255, 255, 255, 210));
        g2.setStroke(new BasicStroke(2f));
        g2.drawRoundRect(photoX, photoY, photoSize, photoSize, arc, arc);

        g2.setColor(new Color(43, 103, 246, 55));
        g2.setStroke(new BasicStroke(1.2f));
        g2.drawRoundRect(photoX + 1, photoY + 1, photoSize - 2, photoSize - 2, arc - 2, arc - 2);

        g2.dispose();
        super.paintComponent(g);
    }

    private void rebuildPhotoDisplay() {
        removeAll();

        JPanel photoInset = new JPanel(new BorderLayout());
        photoInset.setOpaque(false);
        photoInset.setBorder(BorderFactory.createEmptyBorder(GLOW_PADDING, GLOW_PADDING, GLOW_PADDING, GLOW_PADDING));
        photoLabel = createPhotoLabel();
        photoInset.add(photoLabel, BorderLayout.CENTER);
        add(photoInset, BorderLayout.CENTER);
        wireInteractions();

        revalidate();
        repaint();
    }

    @Override
    protected void paintChildren(Graphics g) {
        super.paintChildren(g);

        if (!hoverHintVisible) {
            return;
        }

        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int width = getWidth();
        int height = getHeight();

        g2.setColor(new Color(0, 0, 0, 165));
        g2.fillRoundRect(0, 0, width, height, CORNER_RADIUS, CORNER_RADIUS);

        g2.setColor(Color.WHITE);
        g2.setFont(new Font("Segoe UI", Font.PLAIN, 30));
        String plus = "+";
        FontMetrics plusMetrics = g2.getFontMetrics();
        int plusX = (width - plusMetrics.stringWidth(plus)) / 2;
        int centerY = height / 2;
        g2.drawString(plus, plusX, centerY - 10);

        g2.setFont(Theme.FONT_UI_13_BOLD);
        FontMetrics hintMetrics = g2.getFontMetrics();
        int textAreaWidth = width - (HOVER_TEXT_PADDING * 2);
        String[] hintLines = {"Click to", "change photo"};
        int lineHeight = hintMetrics.getHeight();
        int hintStartY = centerY + hintMetrics.getAscent() + 2;

        for (int i = 0; i < hintLines.length; i++) {
            String line = hintLines[i];
            int lineX = HOVER_TEXT_PADDING + (textAreaWidth - hintMetrics.stringWidth(line)) / 2;
            g2.drawString(line, lineX, hintStartY + (i * lineHeight));
        }

        g2.dispose();
    }

    private void setHoverHintVisible(boolean visible) {
        if (hoverHintVisible == visible) {
            return;
        }
        hoverHintVisible = visible;
        repaint();
    }

    private JLabel createPhotoLabel() {
        ImageIcon imageIcon = DogPhotoDisplay.loadProfilePhotoIcon(dog.getPhotoPath(), PHOTO_SIZE);

        if (imageIcon != null) {
            RoundedImageLabel label = new RoundedImageLabel(imageIcon, CORNER_RADIUS);
            label.setPreferredSize(new Dimension(PHOTO_SIZE, PHOTO_SIZE));
            return label;
        }

        JLabel placeholder = new JLabel("No Image", SwingConstants.CENTER);
        placeholder.setOpaque(true);
        placeholder.setBackground(new Color(235, 238, 244));
        placeholder.setForeground(new Color(120, 126, 140));
        placeholder.setFont(Theme.FONT_UI_13);
        placeholder.setPreferredSize(new Dimension(PHOTO_SIZE, PHOTO_SIZE));
        placeholder.setBorder(BorderFactory.createLineBorder(new Color(210, 214, 222), 1));
        return placeholder;
    }

    private void wireInteractions() {
        String tooltip = "Click to change profile photo";
        setToolTipText(tooltip);
        photoLabel.setToolTipText(tooltip);
        photoLabel.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        photoLabel.addMouseListener(photoInteraction);
    }

    private void chooseNewPhoto() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Select Dog Photo");
        fileChooser.setFileFilter(new FileNameExtensionFilter(
                "Image files", "jpg", "jpeg", "png", "gif"
        ));

        if (fileChooser.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }

        File selectedFile = fileChooser.getSelectedFile();
        try {
            String storedPath = new PhotoStorageService().importPhoto(selectedFile, dog.getDogName());
            dog.setPhotoPath(storedPath);
            rebuildPhotoDisplay();

            if (onPhotoChanged != null) {
                onPhotoChanged.run();
            }
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Could not save photo: " + ex.getMessage(),
                    "Photo Upload Failed",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }
}
