/*
 * @author Ryan Gordon
 * @version 03/24/2026
 *   This class should:
 *      Hold the actual content of the screen
 *      Hold all the sections you see in the UI
 *      The information on the Dashboard should tell the user:
 *          "How is my dog doing right now?"
 *          "What progress have we made?"
 *          "What should I do next?"
 * */

import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;

public class DashboardPanel extends JPanel {

    private boolean DEBUG_SHOW_MEDALS = true;

    private JPanel headerPanel;
    private JPanel recordsPanel;
    private JPanel achievementsPanel;

    private Dog dog;

    public DashboardPanel(Dog dog) {
        this.dog = dog;

        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        setBackground(Color.LIGHT_GRAY);

        buildPanel();
    }

    private void buildHeaderPanel() {
        headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);
        headerPanel.setBorder(BorderFactory.createEmptyBorder(8, 0, 0, 0));

        String photoPath = dog.getPhotoPath();
        ImageIcon imageIcon = null;

        if (photoPath != null && !photoPath.trim().isEmpty()) {
            java.io.File photoFile = new java.io.File(photoPath);

            if (photoFile.exists()) {
                imageIcon = new ImageIcon(photoPath);
            } else {
                java.net.URL imageURL = getClass().getResource("/images/" + photoPath);
                if (imageURL != null) {
                    imageIcon = new ImageIcon(imageURL);
                }
            }
        }

        JLabel photoLabel;
        if (imageIcon != null) {
            Image originalImage = imageIcon.getImage();

            BufferedImage buffered = new BufferedImage(
                    originalImage.getWidth(null),
                    originalImage.getHeight(null),
                    BufferedImage.TYPE_INT_ARGB
            );

            Graphics2D g2 = buffered.createGraphics();
            g2.drawImage(originalImage, 0, 0, null);
            g2.dispose();

            int size = Math.min(buffered.getWidth(), buffered.getHeight());
            int x = (buffered.getWidth() - size) / 2;
            int y = (buffered.getHeight() - size) / 2;

            BufferedImage squareCrop = buffered.getSubimage(x, y, size, size);
            Image scaledImage = squareCrop.getScaledInstance(140, 140, Image.SCALE_SMOOTH);
            ImageIcon scaledIcon = new ImageIcon(scaledImage);

            photoLabel = new RoundedImageLabel(scaledIcon, 30);
            photoLabel.setPreferredSize(new Dimension(140, 140));
        } else {
            photoLabel = new JLabel("No Image", SwingConstants.CENTER);
            photoLabel.setPreferredSize(new Dimension(140, 140));
        }

        photoLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 10));

        JPanel textPanel = new JPanel();
        textPanel.setBorder(BorderFactory.createEmptyBorder(0, 15, 0, 0));
        textPanel.setOpaque(false);
        textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));
        textPanel.setAlignmentY(Component.CENTER_ALIGNMENT);

        JLabel shadowLabel = new JLabel(dog.getDogName());
        shadowLabel.setFont(new Font("Segoe UI", Font.BOLD, 34));
        shadowLabel.setForeground(new Color(0, 0, 0, 25)); // soft shadow
        shadowLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel nameLabel = new JLabel(dog.getDogName());
        nameLabel.setFont(new Font("Segoe UI", Font.BOLD, 34));
        nameLabel.setForeground(new Color(30, 30, 30));
        nameLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel nameWrapper = new JPanel(null);
        nameWrapper.setOpaque(false);
        nameWrapper.setPreferredSize(new Dimension(300, 45));

        shadowLabel.setBounds(1, 1, 300, 45); // slight offset
        nameLabel.setBounds(0, 0, 300, 45);

        nameWrapper.add(shadowLabel);
        nameWrapper.add(nameLabel);

        JLabel infoLabel = new JLabel(dog.getBreed() + " • Age " + dog.getAge());
        infoLabel.setFont(new Font("Segoe UI", Font.PLAIN, 20));
        infoLabel.setForeground(new Color(85, 85, 85));
        infoLabel.setBorder(BorderFactory.createEmptyBorder(6, 0, 0, 0));
        infoLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel statusTextLabel = new JLabel("Status: ");
        statusTextLabel.setFont(new Font("Segoe UI", Font.BOLD, 17));
        statusTextLabel.setForeground(new Color(35, 35, 35));
        statusTextLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel statusValueLabel = new JLabel("Active");
        statusValueLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        statusValueLabel.setForeground(new Color(36, 125, 78));
        statusValueLabel.setBorder(BorderFactory.createEmptyBorder(1, 2, 2, 10));

        StatusIndicator statusIndicator = new StatusIndicator();

        JPanel statusPill = new RoundedPanel(14, new Color(240, 246, 242));
        statusPill.setLayout(new FlowLayout(FlowLayout.CENTER, 4, 6));
        statusPill.setPreferredSize(new Dimension(108, 32));
        statusPill.add(statusIndicator);
        statusPill.add(statusValueLabel);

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

        textPanel.add(nameWrapper);
        textPanel.add(Box.createVerticalStrut(4));
        textPanel.add(infoLabel);
        textPanel.add(Box.createVerticalStrut(8));
        textPanel.add(statusRow);

        JPanel photoWrapper = new JPanel(new BorderLayout());
        photoWrapper.setOpaque(false);
        photoWrapper.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 15));
        photoWrapper.add(photoLabel, BorderLayout.NORTH);

        headerPanel.add(photoWrapper, BorderLayout.WEST);

        JPanel textWrapper = new JPanel(new BorderLayout());
        textWrapper.setOpaque(false);
        textWrapper.add(textPanel, BorderLayout.NORTH);

        headerPanel.add(textWrapper, BorderLayout.CENTER);
    }

    private void buildMainContent() {
        recordsPanel = new JPanel(new BorderLayout(20, 10));
        recordsPanel.setOpaque(false);

        JPanel upperRowPanel = new JPanel(new BorderLayout(20, 0));
        upperRowPanel.setOpaque(false);

        JPanel lowerRowPanel = new JPanel(new BorderLayout(20, 0));
        lowerRowPanel.setOpaque(false);

        JPanel leftPanel = new JPanel(new BorderLayout(0, 20));
        leftPanel.setOpaque(false);

        JPanel rightPanel = new JPanel();
        rightPanel.setOpaque(false);
        rightPanel.setLayout(new BoxLayout(rightPanel, BoxLayout.Y_AXIS));

        JPanel overviewPanel = createSectionPanel("Overview");
        JPanel awardsPanel = createSectionPanel("Awards & Titles");

        JPanel overviewContent = new JPanel(new FlowLayout(FlowLayout.LEFT, 14, 12));
        overviewContent.setOpaque(false);

        StatsCalculator statsCalculator = new StatsCalculator();

        PerformanceRecord bestDock = statsCalculator.getBestRecord(dog, SportType.DOCK_DIVING);
        String bestDockText = bestDock == null ? "--" : String.valueOf(bestDock.getScore());

        double avg = statsCalculator.getAverageScore(dog, SportType.DOCK_DIVING);
        String avgText = avg == 0 ? "--" : String.format("%.2f", avg);

        overviewContent.add(createStatCard(bestDockText, "PERSONAL<br>BEST", new Color(232, 245, 232), new Color(60, 160, 60)));
        overviewContent.add(createStatCard(String.valueOf(statsCalculator.getTotalRecords(dog)), "TOTAL<br>RECORDS", new Color(232, 240, 252), new Color(50, 120, 210)));
        overviewContent.add(createStatCard(String.valueOf(dog.getAchievementCount()), "TITLES<br>EARNED", new Color(255, 248, 220), new Color(220, 170, 30)));
        overviewContent.add(createStatCard(avgText, "AVERAGE<br>SCORE", new Color(245, 240, 250), new Color(150, 100, 200)));

        overviewPanel.add(overviewContent, BorderLayout.CENTER);
        overviewPanel.setPreferredSize(new Dimension(700, 250));

        JPanel awardsContent = new JPanel();
        awardsContent.setOpaque(false);
        awardsContent.setLayout(new BoxLayout(awardsContent, BoxLayout.Y_AXIS));

        JSeparator topLine = new JSeparator();
        topLine.setForeground(new Color(225, 225, 225));
        topLine.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        topLine.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel emptyLabel = new JLabel("Achievements coming soon");
        emptyLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        emptyLabel.setForeground(new Color(90, 90, 90));
        emptyLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        emptyLabel.setBorder(BorderFactory.createEmptyBorder(14, 0, 14, 0));

        JSeparator middleLine = new JSeparator();
        middleLine.setForeground(new Color(225, 225, 225));
        middleLine.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        middleLine.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel medalRow = new JPanel(new GridLayout(1, 2));
        medalRow.setOpaque(false);
        medalRow.setPreferredSize(new Dimension(0, 105));
        medalRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 105));
        medalRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel leftSlot = new JPanel(new GridBagLayout());
        leftSlot.setOpaque(false);

        JPanel rightSlot = new JPanel(new GridBagLayout());
        rightSlot.setOpaque(false);
        rightSlot.setBorder(BorderFactory.createMatteBorder(0, 1, 0, 0, new Color(225, 225, 225)));

        JLabel leftImageLabel = new JLabel();
        leftImageLabel.setHorizontalAlignment(SwingConstants.CENTER);

        JLabel rightImageLabel = new JLabel();
        rightImageLabel.setHorizontalAlignment(SwingConstants.CENTER);

        if (DEBUG_SHOW_MEDALS) {

            // 🔥 TEST MODE — always show medals
            ImageIcon icon1 = new ImageIcon("src/images/medal1.PNG");
            Image scaled1 = icon1.getImage().getScaledInstance(100, 100, Image.SCALE_SMOOTH);
            leftImageLabel.setIcon(new ImageIcon(scaled1));

            ImageIcon icon2 = new ImageIcon("src/images/medal2.PNG");
            Image scaled2 = icon2.getImage().getScaledInstance(100, 100, Image.SCALE_SMOOTH);
            rightImageLabel.setIcon(new ImageIcon(scaled2));

        } else {

            // ✅ REAL LOGIC — only show if achievements exist
            if (dog.getListOfAchievements().size() >= 1) {
                ImageIcon icon1 = new ImageIcon("src/images/medal1.PNG");
                Image scaled1 = icon1.getImage().getScaledInstance(70, 70, Image.SCALE_SMOOTH);
                leftImageLabel.setIcon(new ImageIcon(scaled1));
            }

            if (dog.getListOfAchievements().size() >= 2) {
                ImageIcon icon2 = new ImageIcon("src/images/medal2.PNG");
                Image scaled2 = icon2.getImage().getScaledInstance(70, 70, Image.SCALE_SMOOTH);
                rightImageLabel.setIcon(new ImageIcon(scaled2));
            }
        }

        leftSlot.add(leftImageLabel);
        rightSlot.add(rightImageLabel);

        medalRow.add(leftSlot);
        medalRow.add(rightSlot);

        JSeparator bottomLine = new JSeparator();
        bottomLine.setForeground(new Color(225, 225, 225));
        bottomLine.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        bottomLine.setAlignmentX(Component.LEFT_ALIGNMENT);

        awardsContent.add(topLine);
        awardsContent.add(emptyLabel);
        awardsContent.add(middleLine);
        awardsContent.add(medalRow);
        awardsContent.add(bottomLine);

        Container awardsCenter = (Container) awardsPanel.getComponent(1);
        awardsCenter.add(awardsContent, BorderLayout.CENTER);
        awardsPanel.setPreferredSize(new Dimension(270, 250));

        JPanel graphPanel = createSectionPanel("Performance Over Time");
        JPanel graphPlaceholder = new JPanel();
        graphPlaceholder.setOpaque(false);
        graphPlaceholder.setPreferredSize(new Dimension(600, 160));

        JLabel graphText = new JLabel("Graph coming soon");
        graphText.setBorder(BorderFactory.createEmptyBorder(40, 0, 0, 0));
        graphText.setFont(new Font("Arial", Font.ITALIC, 16));
        graphText.setForeground(new Color(120, 120, 120));
        graphPlaceholder.add(graphText);

        graphPanel.add(graphPlaceholder, BorderLayout.CENTER);
        graphPanel.setPreferredSize(new Dimension(700, 200));

        leftPanel.add(graphPanel, BorderLayout.CENTER);

        awardsPanel.add(awardsContent, BorderLayout.CENTER);

        JPanel goalsPanel = createSectionPanel("Goals");
        goalsPanel.setPreferredSize(new Dimension(260, 230));

        JPanel goalsContent = new JPanel();
        goalsContent.setOpaque(false);
        goalsContent.setLayout(new BoxLayout(goalsContent, BoxLayout.Y_AXIS));

        JLabel goal1 = new JLabel("• Train more frequently");
        goal1.setBorder(BorderFactory.createEmptyBorder(20, 0, 0, 0)); // spacing
        JLabel goal2 = new JLabel("• Beat your personal best");
        JLabel goal3 = new JLabel("• Earn a new title");

        goal1.setFont(new Font("Arial", Font.PLAIN, 14));
        goal2.setFont(new Font("Arial", Font.PLAIN, 14));
        goal3.setFont(new Font("Arial", Font.PLAIN, 14));
        goal1.setForeground(new Color(90, 90, 90));
        goal2.setForeground(new Color(90, 90, 90));
        goal3.setForeground(new Color(90, 90, 90));

        goal1.setAlignmentX(Component.LEFT_ALIGNMENT);
        goal2.setAlignmentX(Component.LEFT_ALIGNMENT);
        goal3.setAlignmentX(Component.LEFT_ALIGNMENT);

        goalsContent.add(goal1);
        goalsContent.add(Box.createVerticalStrut(16));
        goalsContent.add(goal2);
        goalsContent.add(Box.createVerticalStrut(16));
        goalsContent.add(goal3);

        goalsPanel.add(goalsContent, BorderLayout.CENTER);

        awardsPanel.setPreferredSize(new Dimension(260, 170));

        rightPanel.add(awardsPanel);
        rightPanel.add(Box.createVerticalStrut(20));
        rightPanel.add(goalsPanel);

        overviewPanel.add(overviewContent, BorderLayout.CENTER);

        graphPanel.add(graphPlaceholder, BorderLayout.CENTER);
        graphPanel.setPreferredSize(new Dimension(700, 230));

        awardsPanel.setPreferredSize(new Dimension(260, 200));
        goalsPanel.setPreferredSize(new Dimension(260, 260));
        overviewPanel.setPreferredSize(new Dimension(700, 220));
        graphPanel.setPreferredSize(new Dimension(700, 230));

        upperRowPanel.add(headerPanel, BorderLayout.CENTER);
        upperRowPanel.add(awardsPanel, BorderLayout.EAST);

        rightPanel.add(goalsPanel);

        leftPanel.add(overviewPanel, BorderLayout.NORTH);
        leftPanel.add(graphPanel, BorderLayout.CENTER);

        lowerRowPanel.add(leftPanel, BorderLayout.CENTER);
        lowerRowPanel.add(rightPanel, BorderLayout.EAST);

        recordsPanel.add(upperRowPanel, BorderLayout.NORTH);
        recordsPanel.add(lowerRowPanel, BorderLayout.CENTER);
    }

    private JPanel createSectionPanel(String title) {
        JPanel panel = new RoundedPanel(26, Color.WHITE);
        panel.setLayout(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        titleLabel.setForeground(new Color(40, 40, 40));
        // titleLabel.setForeground(new Color(45, 85, 145));

        panel.add(titleLabel, BorderLayout.NORTH);
        JPanel contentWrapper = new JPanel(new BorderLayout());
        contentWrapper.setOpaque(false);
        contentWrapper.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0)); // spacing

        panel.add(contentWrapper, BorderLayout.CENTER);


        return panel;
    }

    private void buildPanel() {
        setBackground(new Color(245, 247, 250));
        setLayout(new BorderLayout(20, 8));
        setBorder(BorderFactory.createEmptyBorder(12, 20, 20, 20));

        buildHeaderPanel();
        buildMainContent();

        add(recordsPanel, BorderLayout.CENTER);
    }

    public void refreshPanel() {
        removeAll();
        buildPanel();
        revalidate();
        repaint();
    }

    private JPanel createStatCard(String value, String label, Color bgColor, Color accentColor) {
        JPanel card = new StatCardPanel(24, Color.WHITE, accentColor);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setOpaque(false);
        card.setPreferredSize(new Dimension(135, 155));
        card.setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));

        JLabel valueLabel = new JLabel(value);
        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 26));
        valueLabel.setForeground(accentColor);
        valueLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        valueLabel.setHorizontalAlignment(SwingConstants.CENTER);

        JLabel textLabel = new JLabel("<html><div style='text-align:center;'>" + label + "</div></html>");
        textLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        textLabel.setForeground(new Color(55, 55, 55));
        textLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        textLabel.setHorizontalAlignment(SwingConstants.CENTER);

        JLabel bottomValueLabel = new JLabel(value);
        bottomValueLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        bottomValueLabel.setForeground(accentColor);
        bottomValueLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        bottomValueLabel.setHorizontalAlignment(SwingConstants.CENTER);

        card.add(Box.createVerticalStrut(8));
        card.add(valueLabel);
        card.add(Box.createVerticalStrut(22));
        card.add(textLabel);
        // card.add(Box.createVerticalGlue());
        // card.add(Box.createVerticalStrut(6));
        // card.add(bottomValueLabel);
        card.add(Box.createVerticalStrut(8));

        return card;
    }

    private JPanel createCardPanel() {
        JPanel panel = new JPanel();
        panel.setBackground(Color.WHITE);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 220, 220)),
                BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));

        return panel;
    }
}
