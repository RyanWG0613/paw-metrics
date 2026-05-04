/*
 * @author Ryan Gordon
 * @version 03/26/2026
 *   This class should:
 *      Display: Photo, Name, Breed, and Age
 * */

import javax.swing.*;
import java.awt.*;

import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.net.URL;
import java.io.File;
import javax.swing.JFileChooser;
import javax.swing.JScrollPane;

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
        contentPanel.setBorder(BorderFactory.createEmptyBorder(12, 20, 20, 20));

        buildHeaderPanel();
        contentPanel.add(headerPanel, BorderLayout.NORTH);

        JPanel lowerPanel = new JPanel(new GridLayout(1, 2, 14, 0));
        lowerPanel.setOpaque(false);

        JPanel leftColumn = new JPanel();
        leftColumn.setOpaque(false);
        leftColumn.setLayout(new BoxLayout(leftColumn, BoxLayout.Y_AXIS));

        JPanel rightColumn = new JPanel();
        rightColumn.setOpaque(false);
        rightColumn.setLayout(new BoxLayout(rightColumn, BoxLayout.Y_AXIS));

        JPanel aboutContent = new JPanel();
        aboutContent.setLayout(new BorderLayout());
        aboutContent.setOpaque(false);

        JPanel aboutPanel = createSectionPanel("About " + dog.getDogName(), aboutContent);

        JTextArea aboutText = new JTextArea(formatValue(dog.getAbout()));
        aboutText.setLineWrap(true);
        aboutText.setWrapStyleWord(true);
        aboutText.setEditable(false);
        aboutText.setOpaque(false);

        aboutContent.add(aboutText, BorderLayout.CENTER);
        aboutPanel.setPreferredSize(new Dimension(0, 235));

        JPanel dogInfoContent = new JPanel();
        dogInfoContent.setLayout(new BoxLayout(dogInfoContent, BoxLayout.Y_AXIS));
        dogInfoContent.setOpaque(false);

        dogInfoContent.add(new JLabel("Sex: " + formatValue(dog.getSex())));
        dogInfoContent.add(new JLabel("Birthday: " + formatValue(dog.getBirthday())));
        dogInfoContent.add(new JLabel("Height: " + formatValue(dog.getHeight())));

        JPanel dogInfoPanel = createSectionPanel("Dog Info", dogInfoContent);
        dogInfoPanel.setPreferredSize(new Dimension(0, 235));

        /* JPanel photosContent = new JPanel(new BorderLayout());
        photosContent.setOpaque(false);
        JPanel photosPanel = createSectionPanel("Photos", photosContent);
        photosPanel.setPreferredSize(new Dimension(0, 315)); */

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
                Image scaledImage = originalImage.getScaledInstance(90, 90, Image.SCALE_SMOOTH);
                photoThumb = new JLabel(new ImageIcon(scaledImage));
            } else {
                photoThumb = new JLabel("No Image", SwingConstants.CENTER);
            }

            photoThumb.setPreferredSize(new Dimension(90, 90));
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
                dog.addExtraPhotoPath(selectedFile.getAbsolutePath());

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

        JPanel photosPanel = createSectionPanel("Photos", photosContent);
        photosPanel.setPreferredSize(new Dimension(0, 315));

        JPanel achievementsContent = new JPanel(new BorderLayout());
        achievementsContent.setOpaque(false);
        JPanel achievementsPanel = createSectionPanel("Achievements", achievementsContent);
        achievementsPanel.setPreferredSize(new Dimension(0, 235));

        JPanel lifetimeStatsContent = new JPanel(new BorderLayout());
        lifetimeStatsContent.setOpaque(false);
        JPanel lifetimeStatsPanel = createSectionPanel("Lifetime Stats", lifetimeStatsContent);
        lifetimeStatsPanel.setPreferredSize(new Dimension(0, 414));

        lifetimeStatsPanel.setPreferredSize(new Dimension(0, 414));

        leftColumn.add(aboutPanel);
        leftColumn.add(Box.createVerticalStrut(14));
        leftColumn.add(dogInfoPanel);
        leftColumn.add(Box.createVerticalStrut(14));
        leftColumn.add(photosPanel);

        rightColumn.add(achievementsPanel);
        rightColumn.add(Box.createVerticalStrut(14));
        rightColumn.add(lifetimeStatsPanel);
        //rightColumn.add(Box.createVerticalStrut(14));
        //rightColumn.add(goalsPanel);

        lowerPanel.add(leftColumn);
        lowerPanel.add(rightColumn);

        contentPanel.add(lowerPanel, BorderLayout.CENTER);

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

    public void refreshPanel() {
        removeAll();
        setLayout(new BorderLayout());
        buildPanel();
        revalidate();
        repaint();
    }

    private void buildHeaderPanel() {

        headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);
        headerPanel.setBorder(BorderFactory.createEmptyBorder(8, 0, 0, 0));

        // java.net.URL imageURL = getClass().getResource("/images/" + dog.getPhotoPath());

        /* JLabel photoLabel;
        if (imageURL != null) {
            ImageIcon imageIcon = new ImageIcon(imageURL);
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
        } */

        JLabel photoLabel;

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

    private String formatValue(String value) {
        if (value == null || value.trim().isEmpty()) {
            return "—";
        }
        return value;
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
