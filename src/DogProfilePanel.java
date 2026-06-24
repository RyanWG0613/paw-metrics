/*
 * @author Ryan Gordon
 * @version 03/26/2026
 *   This class should:
 *      Display: Photo, Name, Breed, and Age
 * */

import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

public class DogProfilePanel extends JPanel {
    private Dog dog;
    private PawMetricsFrame parentFrame;

    private JPanel headerPanel;

    public DogProfilePanel(Dog dog, PawMetricsFrame parentFrame) {
        this.dog = dog;
        this.parentFrame = parentFrame;

        setBackground(new Color(245, 247, 250));
        setLayout(new BorderLayout());
        buildPanel();
    }

    private void buildPanel() {
        removeAll();

        JPanel contentPanel = new JPanel();
        contentPanel.setOpaque(false);
        contentPanel.setLayout(new BorderLayout(0, 14));
        contentPanel.setBorder(BorderFactory.createEmptyBorder(
                PremiumDogHeaderPanel.PAGE_CONTENT_INSETS.top,
                PremiumDogHeaderPanel.PAGE_CONTENT_INSETS.left,
                PremiumDogHeaderPanel.PAGE_CONTENT_INSETS.bottom,
                PremiumDogHeaderPanel.PAGE_CONTENT_INSETS.right
        ));

        buildHeaderPanel();
        contentPanel.add(headerPanel, BorderLayout.NORTH);

        JPanel bodyPanel = new JPanel(new BorderLayout(0, 14));
        bodyPanel.setOpaque(false);

        JPanel dogInfoContent = new JPanel();
        dogInfoContent.setLayout(new BoxLayout(dogInfoContent, BoxLayout.Y_AXIS));
        dogInfoContent.setOpaque(false);

        addInfoFieldIfPresent(dogInfoContent, "Registered Name", dog.getRegisteredNameDisplay());
        addInfoFieldIfPresent(dogInfoContent, "Team Name", dog.getTeamName());
        addInfoFieldIfPresent(dogInfoContent, "Sex", dog.getSex());
        addInfoFieldIfPresent(dogInfoContent, "Birthday", dog.getBirthday());
        addInfoFieldIfPresent(dogInfoContent, "Height", dog.getHeight());

        JPanel dogInfoPanel = createCompactSectionPanel("Dog Info", dogInfoContent, 140);

        JPanel photosContent = new JPanel(new BorderLayout(0, 10));
        photosContent.setOpaque(false);

        JPanel photoListPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        photoListPanel.setOpaque(false);

        String[] selectedPhotoPath = {null};

        for (String photoPath : dog.getExtraPhotoPaths()) {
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

            JLabel photoThumb;

            if (imageIcon != null && imageIcon.getIconWidth() > 0) {
                Image originalImage = imageIcon.getImage();
                Image scaledImage = originalImage.getScaledInstance(70, 70, Image.SCALE_SMOOTH);
                photoThumb = new JLabel(new ImageIcon(scaledImage));
            } else {
                photoThumb = new JLabel("No Image", SwingConstants.CENTER);
            }

            photoThumb.setPreferredSize(new Dimension(70, 70));
            photoThumb.setBorder(BorderFactory.createLineBorder(new Color(210, 210, 210), 2));
            photoThumb.setOpaque(true);
            photoThumb.setBackground(Color.WHITE);

            photoThumb.addMouseListener(new java.awt.event.MouseAdapter() {
                @Override
                public void mouseClicked(java.awt.event.MouseEvent e) {
                    selectedPhotoPath[0] = photoPath;

                    for (Component comp : photoListPanel.getComponents()) {
                        if (comp instanceof JLabel label) {
                            label.setBorder(BorderFactory.createLineBorder(new Color(210, 210, 210), 2));
                        }
                    }

                    photoThumb.setBorder(BorderFactory.createLineBorder(new Color(66, 133, 244), 3));
                }
            });

            photoListPanel.add(photoThumb);
        }

        JScrollPane photosScrollPane = new JScrollPane(photoListPanel);
        photosScrollPane.setBorder(null);
        photosScrollPane.setOpaque(false);
        photosScrollPane.getViewport().setOpaque(false);
        photosScrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        photosScrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        photosScrollPane.setPreferredSize(new Dimension(0, 76));
        photosScrollPane.setMaximumSize(new Dimension(Integer.MAX_VALUE, 76));

        JButton addPhotoButton = new JButton("Add Photo");
        JButton deletePhotoButton = new JButton("Delete Selected");

        addPhotoButton.addActionListener(e -> {
            JFileChooser fileChooser = new JFileChooser();
            fileChooser.setDialogTitle("Select Extra Photo");
            fileChooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter(
                    "Image files", "jpg", "jpeg", "png", "gif"
            ));

            int choice = fileChooser.showOpenDialog(this);
            if (choice == JFileChooser.APPROVE_OPTION) {
                java.io.File selectedFile = fileChooser.getSelectedFile();
                try {
                    String storedPath = new PhotoStorageService().importPhoto(selectedFile, dog.getDogName());
                    dog.addExtraPhotoPath(storedPath);
                } catch (IOException ex) {
                    JOptionPane.showMessageDialog(this, "Could not save photo: " + ex.getMessage());
                    return;
                }

                DataManager dataManager = new DataManager();
                dataManager.saveDogs(parentFrame.getDogs());

                refreshPanel();
            }
        });

        deletePhotoButton.addActionListener(e -> {
            if (selectedPhotoPath[0] == null) {
                JOptionPane.showMessageDialog(this, "Please select a photo to delete.");
                return;
            }

            dog.removeExtraPhotoPath(selectedPhotoPath[0]);

            DataManager dataManager = new DataManager();
            dataManager.saveDogs(parentFrame.getDogs());

            refreshPanel();
        });

        JPanel photoButtonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        photoButtonPanel.setOpaque(false);
        photoButtonPanel.add(addPhotoButton);
        photoButtonPanel.add(deletePhotoButton);

        photosContent.add(photosScrollPane, BorderLayout.CENTER);
        photosContent.add(photoButtonPanel, BorderLayout.SOUTH);

        JPanel photosPanel = createCompactSectionPanel("Photos", photosContent, 175);

        JPanel titleProgressContent = new JPanel(new BorderLayout());
        titleProgressContent.setOpaque(false);
        NaddTitleProgressPanel titleProgressPanel = new NaddTitleProgressPanel(dog, parentFrame);
        titleProgressContent.add(titleProgressPanel, BorderLayout.CENTER);
        JPanel titleProgressPanelWrapper = createCompactSectionPanel("Title Progress", titleProgressContent, 140);

        JPanel lifetimeStatsContent = new JPanel();
        lifetimeStatsContent.setLayout(new BoxLayout(lifetimeStatsContent, BoxLayout.Y_AXIS));
        lifetimeStatsContent.setOpaque(false);
        lifetimeStatsContent.add(buildDockDisciplineStatsPanel());

        JPanel lifetimeStatsScrollHost = new JPanel(new BorderLayout());
        lifetimeStatsScrollHost.setOpaque(false);
        JScrollPane lifetimeStatsScroll = new JScrollPane(lifetimeStatsContent);
        lifetimeStatsScroll.setBorder(null);
        lifetimeStatsScroll.setOpaque(false);
        lifetimeStatsScroll.getViewport().setOpaque(false);
        lifetimeStatsScroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        lifetimeStatsScroll.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        lifetimeStatsScroll.setPreferredSize(new Dimension(0, 132));
        lifetimeStatsScroll.setMaximumSize(new Dimension(Integer.MAX_VALUE, 132));
        lifetimeStatsScrollHost.add(lifetimeStatsScroll, BorderLayout.CENTER);

        JPanel lifetimeStatsPanel = createCompactSectionPanel("Lifetime Stats", lifetimeStatsScrollHost, 205);

        JPanel topRow = new JPanel(new GridLayout(1, 2, 14, 0));
        topRow.setOpaque(false);
        topRow.add(dogInfoPanel);
        topRow.add(titleProgressPanelWrapper);

        JPanel bottomRow = new JPanel(new GridLayout(1, 2, 14, 0));
        bottomRow.setOpaque(false);
        bottomRow.add(photosPanel);
        bottomRow.add(lifetimeStatsPanel);

        JPanel topColumns = new JPanel();
        topColumns.setOpaque(false);
        topColumns.setLayout(new BoxLayout(topColumns, BoxLayout.Y_AXIS));
        topColumns.add(topRow);
        topColumns.add(Box.createVerticalStrut(14));
        topColumns.add(bottomRow);

        JPanel achievementsContent = new JPanel(new BorderLayout());
        achievementsContent.setOpaque(false);
        AchievementListPanel achievementListPanel = new AchievementListPanel(dog);
        achievementsContent.add(achievementListPanel, BorderLayout.CENTER);
        JPanel achievementsPanel = createAchievementsSectionPanel(achievementListPanel);

        bodyPanel.add(topColumns, BorderLayout.NORTH);
        bodyPanel.add(achievementsPanel, BorderLayout.CENTER);

        contentPanel.add(bodyPanel, BorderLayout.CENTER);

        add(contentPanel, BorderLayout.CENTER);

        revalidate();
        repaint();
    }

    private JPanel createSectionPanel(String title, JPanel contentWrapper)
    {
        JPanel panel = new RoundedPanel(26, Color.WHITE);
        panel.setLayout(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        titleLabel.setForeground(new Color(40, 40, 40));

        panel.add(titleLabel, BorderLayout.NORTH);

        contentWrapper.setOpaque(false);
        contentWrapper.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));

        panel.add(contentWrapper, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createCompactSectionPanel(String title, JPanel contentWrapper, int maxHeight) {
        JPanel panel = createSectionPanel(title, contentWrapper);
        panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, maxHeight));
        return panel;
    }

    private JPanel createAchievementsSectionPanel(AchievementListPanel achievementListPanel) {
        JPanel panel = new RoundedPanel(26, Color.WHITE);
        panel.setLayout(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));
        panel.setMinimumSize(new Dimension(0, 420));
        panel.setPreferredSize(new Dimension(0, 420));
        panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));

        JLabel titleLabel = new JLabel("Achievements");
        titleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        titleLabel.setForeground(new Color(40, 40, 40));

        JPanel headerRow = new JPanel(new BorderLayout(12, 0));
        headerRow.setOpaque(false);
        headerRow.add(titleLabel, BorderLayout.WEST);
        headerRow.add(achievementListPanel.getFilterBarPanel(), BorderLayout.EAST);

        panel.add(headerRow, BorderLayout.NORTH);

        JPanel contentWrapper = new JPanel(new BorderLayout());
        contentWrapper.setOpaque(false);
        contentWrapper.setBorder(BorderFactory.createEmptyBorder(8, 0, 0, 0));
        contentWrapper.add(achievementListPanel, BorderLayout.CENTER);
        panel.add(contentWrapper, BorderLayout.CENTER);

        return panel;
    }

    public void refreshPanel() {
        removeAll();
        setLayout(new BorderLayout());
        buildPanel();
        revalidate();
        repaint();
    }

    private void buildHeaderPanel() {
        JPanel identityPanel = PremiumDogHeaderPanel.buildWithPhotoPicker(
                dog,
                this,
                () -> {
                    new DataManager().saveDogs(parentFrame.getDogs());
                    parentFrame.refreshAfterDogUpdated();
                },
                () -> {
                    new DataManager().saveDogs(parentFrame.getDogs());
                    parentFrame.refreshAfterDogUpdated();
                }
        );

        JButton exportReportButton = new JButton("Export Report");
        exportReportButton.setFont(new Font("Segoe UI", Font.BOLD, 13));
        exportReportButton.addActionListener(e -> ReportExportDialog.show(this, dog));

        JButton shareCardButton = new JButton("Share Card");
        shareCardButton.setFont(new Font("Segoe UI", Font.BOLD, 13));
        shareCardButton.addActionListener(e -> ShareCardExportDialog.show(this, dog));

        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actionPanel.setOpaque(false);
        actionPanel.add(shareCardButton);
        actionPanel.add(exportReportButton);

        headerPanel = PremiumDogHeaderPanel.buildPageRow(identityPanel, actionPanel);
    }

    private JLabel createInfoLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(Theme.FONT_UI_13);
        label.setForeground(Theme.TEXT_DARK);
        return label;
    }

    private void addInfoFieldIfPresent(JPanel panel, String label, String value) {
        if (!hasDisplayValue(value)) {
            return;
        }

        JLabel infoLabel = createInfoLabel(label + ": " + value.trim());
        infoLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(infoLabel);
        panel.add(Box.createVerticalStrut(2));
    }

    private boolean hasDisplayValue(String value) {
        return value != null && !value.trim().isEmpty();
    }

    private JPanel buildDockDisciplineStatsPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setOpaque(false);

        DockDivision division = dog.getCurrentNaddDivision();
        if (division != null && division != DockDivision.UNSPECIFIED) {
            JLabel divisionLabel = new JLabel("Current NADD Division: " + division.getDisplayName());
            divisionLabel.setFont(Theme.FONT_UI_13);
            divisionLabel.setForeground(Theme.TEXT_SUBTLE);
            divisionLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
            divisionLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 8, 0));
            panel.add(divisionLabel);
        }

        boolean hasDockRecords = false;
        for (DockDiscipline discipline : DockDiscipline.selectableValues()) {
            int count = DockStatsService.getRecordCount(dog, discipline);
            if (count <= 0) {
                continue;
            }

            hasDockRecords = true;
            PerformanceRecord best = DockStatsService.getBestRecord(dog, discipline);
            String pbText = best == null ? "--" : DockScoreFormatter.formatRecordScore(best);
            JLabel row = new JLabel(discipline.getDisplayName() + ": PB " + pbText + "  •  " + count + " runs");
            row.setFont(Theme.FONT_UI_13);
            row.setForeground(Theme.TEXT_DARK);
            row.setAlignmentX(Component.LEFT_ALIGNMENT);
            row.setBorder(BorderFactory.createEmptyBorder(0, 0, 4, 0));
            panel.add(row);
        }

        if (!hasDockRecords) {
            JLabel empty = new JLabel(EmptyStateCopy.NO_GRAPH_DATA);
            empty.setFont(Theme.FONT_UI_13);
            empty.setForeground(Theme.TEXT_SUBTLE);
            empty.setAlignmentX(Component.LEFT_ALIGNMENT);
            panel.add(empty);
        }

        return panel;
    }

    private void openEditDogDialog() {
        JTextArea aboutArea = new JTextArea(dog.getAbout(), 5, 20);
        JTextField sexField = new JTextField(dog.getSex(), 15);
        JTextField birthdayField = new JTextField(dog.getBirthday(), 15);
        JTextField heightField = new JTextField(dog.getHeight(), 15);

        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0;
        gbc.gridy = 0;

        panel.add(new JLabel("About:"), gbc);
        gbc.gridy++;
        gbc.gridwidth = 2;
        JScrollPane aboutScroll = new JScrollPane(aboutArea);
        aboutScroll.setPreferredSize(new Dimension(300, 100));
        panel.add(aboutScroll, gbc);

        gbc.gridy++;
        gbc.gridwidth = 1;
        panel.add(new JLabel("Sex:"), gbc);
        gbc.gridx = 1;
        panel.add(sexField, gbc);

        gbc.gridx = 0;
        gbc.gridy++;
        panel.add(new JLabel("Birthday:"), gbc);
        gbc.gridx = 1;
        panel.add(birthdayField, gbc);

        gbc.gridx = 0;
        gbc.gridy++;
        panel.add(new JLabel("Height:"), gbc);
        gbc.gridx = 1;
        panel.add(heightField, gbc);

        int result = JOptionPane.showConfirmDialog(
                this,
                panel,
                "Edit Dog Info",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );

        if (result == JOptionPane.OK_OPTION) {
            dog.setAbout(aboutArea.getText().trim());
            dog.setSex(sexField.getText().trim());
            dog.setBirthday(birthdayField.getText().trim());
            dog.setHeight(heightField.getText().trim());

            refreshPanel();
        }
    }
}
