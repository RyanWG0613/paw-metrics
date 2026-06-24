/*
 * @author Ryan Gordon
 * @version 03/24/2026
 *   This class should:
 *      Contain the main window
 *      Set the title, size, close operations, location
 * */

import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;

public class PawMetricsFrame extends JFrame {

    private ArrayList<Dog> dogs;
    private Dog dog;

    private CardLayout cardLayout;
    private JPanel cardPanel;
    private DeleteRecordPanel deleteRecordPanel;
    private EditRecordPanel editRecordPanel;
    private JComboBox<String> dogSelector;

    private DashboardPanel dashboardPanel;
    private DogProfilePanel dogProfilePanel;
    private RecordEntryPanel recordEntryPanel;
    private HistoryPanel historyPanel;
    private SettingsPanel settingsPanel;

    private JButton dashboardButton;
    private JButton profileButton;
    private JButton historyButton;
    private JButton settingsButton;
    private JButton entryButton;
    private JButton addDogButton;

    private String returnView = "Dashboard";
    private JPanel mainPanel;

    public PawMetricsFrame(ArrayList<Dog> dogs, Dog selectedDog)
    {
        this.dogs = dogs;
        this.dog = selectedDog;

        setTitle("PawMetrics");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        mainPanel = new JPanel(new BorderLayout());
        mainPanel.setOpaque(true);
        mainPanel.setBackground(Theme.SURFACE_BG);

        buildNavigation();
        buildCards();

        setContentPane(mainPanel);
        setSize(1200, 800);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setLocationRelativeTo(null);
        setVisible(true);
        requestFocusInWindow();
    }

    private void buildNavigation() {

        dogSelector = new JComboBox<>();
        dogSelector.setFont(Theme.FONT_UI_16);
        dogSelector.setPreferredSize(new Dimension(160, 36));

        for (Dog d : dogs)
        {
            dogSelector.addItem(d.getDogName());
        }

        dogSelector.setSelectedItem(dog.getDogName());


        //JPanel navPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 6, 10));
        JPanel navPanel = new JPanel(new BorderLayout());
        //navPanel.setOpaque(true);
        navPanel.setBackground(Theme.NAV_BG);
        navPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        buttonPanel.setOpaque(false);

        JPanel selectorPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        selectorPanel.setOpaque(false);

        // Create the tabs for navigation
        dashboardButton = new RoundedNavButton("Dashboard");
        profileButton = new RoundedNavButton("Dog Profile");
        historyButton = new RoundedNavButton("History");
        settingsButton = new RoundedNavButton("Settings");
        JButton quickLogButton = new RoundedNavButton("Quick Log");
        addDogButton = new RoundedNavButton("+ Add Dog");

        styleNavButton(dashboardButton);
        styleNavButton(profileButton);
        styleNavButton(historyButton);
        styleNavButton(settingsButton);
        styleNavButton(quickLogButton);
        styleNavButton(addDogButton);

        RoundedNavButton.applyUniformTabSizes(
                (RoundedNavButton) dashboardButton,
                (RoundedNavButton) profileButton,
                (RoundedNavButton) historyButton,
                (RoundedNavButton) settingsButton
        );
        ((RoundedNavButton) addDogButton).applyActionButtonSize();
        ((RoundedNavButton) quickLogButton).applyActionButtonSize();

        dashboardButton.addActionListener(e -> {
            setSelectedNavButton(dashboardButton);
            showDashboard();
        });

        profileButton.addActionListener(e -> {
            setSelectedNavButton(profileButton);
            showProfile();
        });

        historyButton.addActionListener(e -> {
            setSelectedNavButton(historyButton);
            showHistory();
        });

        settingsButton.addActionListener(e -> {
            setSelectedNavButton(settingsButton);
            showSettings();
        });

        dogSelector.addActionListener(e -> switchDog());
        quickLogButton.addActionListener(e -> QuickLogDialog.show(this, dog, this));
        addDogButton.addActionListener(e -> showAddDogDialog());

        buttonPanel.add(dashboardButton);
        buttonPanel.add(profileButton);
        buttonPanel.add(historyButton);
        buttonPanel.add(settingsButton);

        selectorPanel.add(quickLogButton);
        selectorPanel.add(addDogButton);
        selectorPanel.add(dogSelector);

        setSelectedNavButton(dashboardButton);

        JPanel navContent = new JPanel(new BorderLayout(16, 0));
        navContent.setOpaque(false);
        navContent.add(buttonPanel, BorderLayout.WEST);
        navContent.add(selectorPanel, BorderLayout.EAST);

        navPanel.add(navContent, BorderLayout.CENTER);

        mainPanel.add(navPanel, BorderLayout.NORTH);
    }

    private void styleNavButton(JButton button) {
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setContentAreaFilled(false);
        button.setOpaque(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    private void buildCards() {
        cardLayout = new CardLayout();
        cardPanel = new JPanel(cardLayout);
        cardPanel.setBackground(new Color(245, 245, 245));

        dashboardPanel = new DashboardPanel(dog, this);
        dogProfilePanel = new DogProfilePanel(dog, this);
        recordEntryPanel = new RecordEntryPanel(dog, this);
        historyPanel = new HistoryPanel(dog, this);
        settingsPanel = new SettingsPanel(dog, this);
        deleteRecordPanel = new DeleteRecordPanel(dog, this);
        editRecordPanel = new EditRecordPanel(dog, this);

        cardPanel.add(dashboardPanel, "Dashboard");
        cardPanel.add(dogProfilePanel, "Profile");
        cardPanel.add(recordEntryPanel, "Entry");
        cardPanel.add(historyPanel, "History");
        cardPanel.add(settingsPanel, "Settings");
        cardPanel.add(deleteRecordPanel, "Delete");
        cardPanel.add(editRecordPanel, "Edit");

        mainPanel.add(cardPanel, BorderLayout.CENTER);

        cardLayout.show(cardPanel, "Dashboard");
    }

    public void showDashboard() {
        setSelectedNavButton(dashboardButton);
        dashboardPanel.refreshPanel();
        cardLayout.show(cardPanel, "Dashboard");
    }

    public void showProfile() {
        setSelectedNavButton(profileButton);
        dogProfilePanel.refreshPanel();
        cardLayout.show(cardPanel, "Profile");
    }

    public void showHistory() {
        setSelectedNavButton(historyButton);
        historyPanel.refreshPanel();
        cardLayout.show(cardPanel, "History");
    }

    public void showSettings() {
        setSelectedNavButton(settingsButton);
        settingsPanel.refreshPanel();
        cardLayout.show(cardPanel, "Settings");
    }

    public void showRecordEntry(String returnView) {
        this.returnView = returnView;
        recordEntryPanel.prepareAddMode();
        cardLayout.show(cardPanel, "Entry");
    }

    public void showRecordEdit(PerformanceRecord record) {
        recordEntryPanel.prepareEditMode(record);
        cardLayout.show(cardPanel, "Entry");
    }

    public void showDeleteRecordPanel()
    {
        deleteRecordPanel.refreshPanel();
        cardLayout.show(cardPanel, "Delete");
        revalidate();
        repaint();
    }

    public void showEditRecordPanel() {
        editRecordPanel.refreshPanel();
        cardLayout.show(cardPanel, "Edit");
        revalidate();
        repaint();
    }

    public void returnToPreviousView() {
        dashboardPanel.refreshPanel();
        dogProfilePanel.refreshPanel();
        historyPanel.refreshPanel();
        settingsPanel.refreshPanel();
        deleteRecordPanel.refreshPanel();
        editRecordPanel.refreshPanel();
        recordEntryPanel.prepareAddMode();

        if (returnView.equals("Profile")) {
            setSelectedNavButton(profileButton);
            cardLayout.show(cardPanel, "Profile");
        } else if (returnView.equals("History")) {
            setSelectedNavButton(historyButton);
            cardLayout.show(cardPanel, "History");
        } else if (returnView.equals("Settings")) {
            setSelectedNavButton(settingsButton);
            cardLayout.show(cardPanel, "Settings");
        } else {
            setSelectedNavButton(dashboardButton);
            cardLayout.show(cardPanel, "Dashboard");
        }

        revalidate();
        repaint();
    }

    private void setSelectedNavButton(JButton selectedButton) {
        ((RoundedNavButton) dashboardButton).setSelectedTab(false);
        ((RoundedNavButton) profileButton).setSelectedTab(false);
        ((RoundedNavButton) historyButton).setSelectedTab(false);
        ((RoundedNavButton) settingsButton).setSelectedTab(false);

        ((RoundedNavButton) selectedButton).setSelectedTab(true);
    }

    public void setReturnView(String returnView) {
        this.returnView = returnView;
    }

    private void switchDog()
    {
        String selectedName = (String) dogSelector.getSelectedItem();

        for (Dog d : dogs)
        {
            if (d.getDogName().equals(selectedName))
            {
                this.dog = d;
                break;
            }
        }

        refreshAllPanels();
    }

    private void refreshAllPanels()
    {
        dashboardPanel = new DashboardPanel(dog, this);
        dogProfilePanel = new DogProfilePanel(dog, this);
        recordEntryPanel = new RecordEntryPanel(dog, this);
        historyPanel = new HistoryPanel(dog, this);
        settingsPanel = new SettingsPanel(dog, this);
        deleteRecordPanel = new DeleteRecordPanel(dog, this);
        editRecordPanel = new EditRecordPanel(dog, this);

        cardPanel.removeAll();

        cardPanel.add(dashboardPanel, "Dashboard");
        cardPanel.add(dogProfilePanel, "Profile");
        cardPanel.add(recordEntryPanel, "Entry");
        cardPanel.add(historyPanel, "History");
        cardPanel.add(settingsPanel, "Settings");
        cardPanel.add(deleteRecordPanel, "Delete");
        cardPanel.add(editRecordPanel, "Edit");

        // cardLayout.show(cardPanel, "Dashboard");

        revalidate();
        repaint();
    }

    public void deleteCurrentDog() {
        if (dog == null) {
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to delete " + dog.getDogName() + "?",
                "Delete Dog",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        String deletedDogName = dog.getDogName();
        dogs.remove(dog);

        DataManager dataManager = new DataManager();
        dataManager.saveDogs(dogs);

        dogSelector.removeItem(deletedDogName);

        if (dogs.isEmpty()) {
            dog = null;
            JOptionPane.showMessageDialog(this, "No dogs remaining.");
            return;
        }

        dog = dogs.get(0);
        dogSelector.setSelectedItem(dog.getDogName());

        refreshAllPanels();
        showDashboard();
    }

    private void showAddDogDialog()
    {
        while (true)
        {
            JTextField nameField = new JTextField();
            JTextField breedField = new JTextField();
            JTextField ageField = new JTextField();
            String[] photoPathHolder = {""};
            JPanel photoUploadPanel = createPhotoUploadPanel("", photoPathHolder, nameField.getText().trim());

            JTextField sexField = new JTextField();
            JTextField birthdayField = new JTextField();
            JTextField heightField = new JTextField();
            JTextField registeredNameField = new JTextField();
            JTextField teamNameField = new JTextField();
            JTextArea aboutArea = new JTextArea(4, 20);
            aboutArea.setLineWrap(true);
            aboutArea.setWrapStyleWord(true);

            JPanel panel = new JPanel();
            panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

            JLabel requiredLabel = new JLabel("Required:");
            requiredLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
            requiredLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

            JPanel requiredGrid = new JPanel(new GridLayout(4, 2, 10, 10));
            requiredGrid.setAlignmentX(Component.LEFT_ALIGNMENT);

            requiredGrid.add(new JLabel("Dog Name:"));
            requiredGrid.add(nameField);
            requiredGrid.add(new JLabel("Breed:"));
            requiredGrid.add(breedField);
            requiredGrid.add(new JLabel("Age:"));
            requiredGrid.add(ageField);
            requiredGrid.add(new JLabel("Photo:"));
            requiredGrid.add(photoUploadPanel);

            JLabel optionalLabel = new JLabel("Optional:");
            optionalLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
            optionalLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

            JPanel optionalGrid = new JPanel(new GridLayout(5, 2, 10, 10));
            optionalGrid.setAlignmentX(Component.LEFT_ALIGNMENT);

            optionalGrid.add(new JLabel("Sex:"));
            optionalGrid.add(sexField);
            optionalGrid.add(new JLabel("Birthday:"));
            optionalGrid.add(birthdayField);
            optionalGrid.add(new JLabel("Height:"));
            optionalGrid.add(heightField);
            optionalGrid.add(new JLabel("Registered Name:"));
            optionalGrid.add(registeredNameField);
            optionalGrid.add(new JLabel("Team Name:"));
            optionalGrid.add(teamNameField);

            JLabel aboutLabel = new JLabel("About:");
            aboutLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

            JScrollPane aboutScrollPane = new JScrollPane(aboutArea);
            aboutScrollPane.setAlignmentX(Component.LEFT_ALIGNMENT);

            panel.add(requiredLabel);
            panel.add(Box.createVerticalStrut(8));
            panel.add(requiredGrid);
            panel.add(Box.createVerticalStrut(15));
            panel.add(optionalLabel);
            panel.add(Box.createVerticalStrut(8));
            panel.add(optionalGrid);
            panel.add(Box.createVerticalStrut(10));
            panel.add(aboutLabel);
            panel.add(Box.createVerticalStrut(5));
            panel.add(aboutScrollPane);

            int result = JOptionPane.showConfirmDialog(
                    this,
                    panel,
                    "Add New Dog",
                    JOptionPane.OK_CANCEL_OPTION,
                    JOptionPane.PLAIN_MESSAGE
            );

            if (result != JOptionPane.OK_OPTION)
            {
                return;
            }

            String name = nameField.getText().trim();
            String breed = breedField.getText().trim();
            String ageText = ageField.getText().trim();
            String photoPath = photoPathHolder[0].trim();

            String sex = sexField.getText().trim();
            String birthday = birthdayField.getText().trim();
            String height = heightField.getText().trim();
            String registeredName = registeredNameField.getText().trim();
            String teamName = teamNameField.getText().trim();
            String about = aboutArea.getText().trim();

            if (name.isEmpty())
            {
                JOptionPane.showMessageDialog(this, "Dog Name is required.");
                continue;
            }

            if (breed.isEmpty())
            {
                JOptionPane.showMessageDialog(this, "Breed is required.");
                continue;
            }

            if (ageText.isEmpty())
            {
                JOptionPane.showMessageDialog(this, "Age is required.");
                continue;
            }

            try
            {
                int age = Integer.parseInt(ageText);

                if (age < 0)
                {
                    JOptionPane.showMessageDialog(this, "Age cannot be negative.");
                    continue;
                }

                Dog newDog = new Dog(
                        name,
                        breed,
                        age,
                        photoPath,
                        sex,
                        birthday,
                        height,
                        about
                );
                newDog.setRegisteredName(registeredName);
                newDog.setTeamName(teamName);

                dogs.add(newDog);

                DataManager dataManager = new DataManager();
                dataManager.saveDogs(dogs);

                dogSelector.addItem(newDog.getDogName());
                dogSelector.setSelectedItem(newDog.getDogName());

                dog = newDog;
                refreshAllPanels();
                return;
            }
            catch (NumberFormatException ex)
            {
                JOptionPane.showMessageDialog(this, "Age must be a valid whole number.");
            }
        }
    }

    public void showEditDogDialog()
    {
        if (dog == null) {
            JOptionPane.showMessageDialog(this, "No dog selected.");
            return;
        }

        while (true)
        {
            JTextField nameField = new JTextField(dog.getDogName());
            JTextField breedField = new JTextField(dog.getBreed());
            JTextField ageField = new JTextField(String.valueOf(dog.getAge()));
            String[] photoPathHolder = {dog.getPhotoPath() != null ? dog.getPhotoPath() : ""};
            JPanel photoUploadPanel = createPhotoUploadPanel(photoPathHolder[0], photoPathHolder, dog.getDogName());

            JTextField sexField = new JTextField(dog.getSex());
            JTextField birthdayField = new JTextField(dog.getBirthday());
            JTextField heightField = new JTextField(dog.getHeight());
            JTextField registeredNameField = new JTextField(dog.getRegisteredName() != null ? dog.getRegisteredName() : "");
            JTextField teamNameField = new JTextField(dog.getTeamName() != null ? dog.getTeamName() : "");

            JTextArea aboutArea = new JTextArea(dog.getAbout(), 4, 20);
            aboutArea.setLineWrap(true);
            aboutArea.setWrapStyleWord(true);

            JPanel panel = new JPanel();
            panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

            panel.add(new JLabel("Dog Name:"));
            panel.add(nameField);

            panel.add(new JLabel("Breed:"));
            panel.add(breedField);

            panel.add(new JLabel("Age:"));
            panel.add(ageField);

            panel.add(new JLabel("Photo:"));
            panel.add(photoUploadPanel);

            panel.add(new JLabel("Sex:"));
            panel.add(sexField);

            panel.add(new JLabel("Birthday:"));
            panel.add(birthdayField);

            panel.add(new JLabel("Height:"));
            panel.add(heightField);

            panel.add(new JLabel("Registered Name:"));
            panel.add(registeredNameField);

            panel.add(new JLabel("Team Name:"));
            panel.add(teamNameField);

            panel.add(new JLabel("About:"));
            panel.add(new JScrollPane(aboutArea));

            panel.add(new JLabel("Current NADD Division:"));
            JComboBox<DockDivision> divisionBox = new JComboBox<>(DockDivision.selectableValues());
            DockFormDefaults.selectDivision(divisionBox, dog.getCurrentNaddDivision());
            panel.add(divisionBox);

            panel.add(new JLabel("Status:"));
            JComboBox<DogStatus> statusBox = new JComboBox<>(DogStatus.values());
            statusBox.setSelectedItem(dog.getStatus());
            panel.add(statusBox);

            int result = JOptionPane.showConfirmDialog(
                    this,
                    panel,
                    "Edit Dog",
                    JOptionPane.OK_CANCEL_OPTION,
                    JOptionPane.PLAIN_MESSAGE
            );

            if (result != JOptionPane.OK_OPTION)
            {
                return;
            }

            String name = nameField.getText().trim();
            String breed = breedField.getText().trim();
            String ageText = ageField.getText().trim();

            if (name.isEmpty() || breed.isEmpty() || ageText.isEmpty())
            {
                JOptionPane.showMessageDialog(this, "Name, Breed, and Age are required.");
                continue;
            }

            try
            {
                int age = Integer.parseInt(ageText);

                if (age < 0)
                {
                    JOptionPane.showMessageDialog(this, "Age cannot be negative.");
                    continue;
                }

                dog.setDogName(name);
                dog.setBreed(breed);
                dog.setAge(age);
                dog.setPhotoPath(photoPathHolder[0].trim());

                dog.setSex(sexField.getText().trim());
                dog.setBirthday(birthdayField.getText().trim());
                dog.setHeight(heightField.getText().trim());
                dog.setRegisteredName(registeredNameField.getText().trim());
                dog.setTeamName(teamNameField.getText().trim());
                dog.setAbout(aboutArea.getText().trim());
                dog.setCurrentNaddDivision((DockDivision) divisionBox.getSelectedItem());
                dog.setStatus((DogStatus) statusBox.getSelectedItem());

                DataManager dataManager = new DataManager();
                dataManager.saveDogs(dogs);

                refreshAllPanels();
                showProfile();
                return;
            }
            catch (NumberFormatException ex)
            {
                JOptionPane.showMessageDialog(this, "Age must be a valid number.");
            }
        }
    }

    public ArrayList<Dog> getDogs() {
        return dogs;
    }

    public void applyImportedDogs(ArrayList<Dog> importedDogs) {
        this.dogs = importedDogs;

        dogSelector.removeAllItems();
        for (Dog importedDog : dogs) {
            dogSelector.addItem(importedDog.getDogName());
        }

        if (dogs.isEmpty()) {
            dog = null;
            return;
        }

        dog = dogs.get(0);
        dogSelector.setSelectedItem(dog.getDogName());
        refreshAllPanels();
        showDashboard();
        setSelectedNavButton(dashboardButton);
    }

    public void refreshDashboardPanel() {
        dashboardPanel.refreshPanel();
    }

    public void refreshAfterRecordSaved() {
        refreshDashboardPanel();
        historyPanel.refreshPanel();
        dogProfilePanel.refreshPanel();
    }

    public void refreshAfterDogUpdated() {
        dashboardPanel.refreshPanel();
        dogProfilePanel.refreshPanel();
    }

    private JPanel createPhotoUploadPanel(String initialPath, String[] photoPathHolder, String dogNameForPhoto) {
        photoPathHolder[0] = initialPath != null ? initialPath : "";

        JLabel statusLabel = new JLabel(photoDisplayName(photoPathHolder[0]));
        statusLabel.setForeground(photoPathHolder[0].isEmpty()
                ? new Color(120, 120, 120)
                : Color.BLACK);

        JButton uploadPhotoButton = new JButton("Upload Photo");
        uploadPhotoButton.addActionListener(e -> {
            JFileChooser fileChooser = new JFileChooser();
            fileChooser.setDialogTitle("Select Dog Photo");
            fileChooser.setFileFilter(new FileNameExtensionFilter(
                    "Image files", "jpg", "jpeg", "png", "gif"
            ));

            if (fileChooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
                File selectedFile = fileChooser.getSelectedFile();
                try {
                    String dogName = dogNameForPhoto == null || dogNameForPhoto.isBlank()
                            ? "dog"
                            : dogNameForPhoto.trim();
                    photoPathHolder[0] = new PhotoStorageService().importPhoto(selectedFile, dogName);
                    statusLabel.setText(selectedFile.getName());
                    statusLabel.setForeground(Color.BLACK);
                } catch (IOException ex) {
                    JOptionPane.showMessageDialog(this, "Could not save photo: " + ex.getMessage());
                }
            }
        });

        JPanel panel = new JPanel(new BorderLayout(8, 0));
        panel.add(statusLabel, BorderLayout.CENTER);
        panel.add(uploadPhotoButton, BorderLayout.EAST);
        return panel;
    }

    private static String photoDisplayName(String path) {
        if (path == null || path.trim().isEmpty()) {
            return "No photo selected";
        }
        return new File(path).getName();
    }
}
