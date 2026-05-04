/*
 * @author Ryan Gordon
 * @version 03/24/2026
 *   This class should:
 *      Contain the main window
 *      Set the title, size, close operations, location
 * */

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import javax.swing.JFileChooser;

public class PawMetricsFrame extends JFrame {

    private ArrayList<Dog> dogs;
    private Dog dog;

    private CardLayout cardLayout;
    private JPanel cardPanel;
    private DeleteRecordPanel deleteRecordPanel;
    private JComboBox<String> dogSelector;

    private DashboardPanel dashboardPanel;
    private DogProfilePanel dogProfilePanel;
    private RecordEntryPanel recordEntryPanel;
    private HistoryPanel historyPanel;

    private JButton dashboardButton;
    private JButton profileButton;
    private JButton historyButton;
    private JButton entryButton;
    private JButton addDogButton;

    private String returnView = "Dashboard";

    public PawMetricsFrame(ArrayList<Dog> dogs, Dog selectedDog)
    {
        this.dogs = dogs;
        this.dog = selectedDog;

        setTitle("PawMetrics");
        setSize(980, 860);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        setLayout(new BorderLayout());

        buildNavigation();
        buildCards();

        setVisible(true);
    }

    private void buildNavigation() {

        dogSelector = new JComboBox<>();
        dogSelector.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        dogSelector.setPreferredSize(new Dimension(160, 36));

        for (Dog d : dogs)
        {
            dogSelector.addItem(d.getDogName());
        }

        dogSelector.setSelectedItem(dog.getDogName());


        //JPanel navPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 6, 10));
        JPanel navPanel = new JPanel(new BorderLayout());
        //navPanel.setOpaque(true);
        navPanel.setBackground(Color.decode("#3FA7D6"));
        navPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 0));
        buttonPanel.setOpaque(false);

        JPanel selectorPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        selectorPanel.setOpaque(false);

        // Create the tabs for navigation
        dashboardButton = new RoundedNavButton("Dashboard");
        profileButton = new RoundedNavButton("Dog Profile");
        historyButton = new RoundedNavButton("History");
        JButton editDogButton = new RoundedNavButton("Edit Dog");
        JButton addDogButton = new RoundedNavButton("+ Add Dog");
        JButton deleteDogButton = new RoundedNavButton("Delete Dog");

        editDogButton.setMargin(new Insets(0, 0, 0, 0));
        addDogButton.setMargin(new Insets(0, 0, 0, 0));
        deleteDogButton.setMargin(new Insets(0, 0, 0, 0));

        styleNavButton(dashboardButton);
        styleNavButton(profileButton);
        styleNavButton(historyButton);
        styleNavButton(editDogButton);
        styleNavButton(addDogButton);
        styleNavButton(deleteDogButton);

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

        editDogButton.addActionListener(e -> showEditDogDialog());
        deleteDogButton.addActionListener(e -> deleteCurrentDog());
        dogSelector.addActionListener(e -> switchDog());
        addDogButton.addActionListener(e -> showAddDogDialog());

        buttonPanel.add(dashboardButton);
        buttonPanel.add(profileButton);
        buttonPanel.add(historyButton);

        selectorPanel.add(editDogButton);
        selectorPanel.add(deleteDogButton);
        selectorPanel.add(addDogButton);
        selectorPanel.add(dogSelector);

        setSelectedNavButton(dashboardButton);

        navPanel.add(buttonPanel, BorderLayout.CENTER);
        navPanel.add(selectorPanel, BorderLayout.EAST);

        add(navPanel, BorderLayout.NORTH);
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

        dashboardPanel = new DashboardPanel(dog);
        dogProfilePanel = new DogProfilePanel(dog, this);
        recordEntryPanel = new RecordEntryPanel(dog, this);
        historyPanel = new HistoryPanel(dog, this);
        deleteRecordPanel = new DeleteRecordPanel(dog, this);

        cardPanel.add(dashboardPanel, "Dashboard");
        cardPanel.add(dogProfilePanel, "Profile");
        cardPanel.add(recordEntryPanel, "Entry");
        cardPanel.add(historyPanel, "History");
        cardPanel.add(deleteRecordPanel, "Delete");

        add(cardPanel, BorderLayout.CENTER);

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

    public void showRecordEntry(String returnView) {
        this.returnView = returnView;
        cardLayout.show(cardPanel, "Entry");
    }

    public void showDeleteRecordPanel()
    {
        deleteRecordPanel.refreshPanel();
        cardLayout.show(cardPanel, "Delete");
        revalidate();
        repaint();
    }

    public void returnToPreviousView() {
        dashboardPanel.refreshPanel();
        dogProfilePanel.refreshPanel();
        historyPanel.refreshPanel();
        deleteRecordPanel.refreshPanel();

        if (returnView.equals("Profile")) {
            setSelectedNavButton(profileButton);
            cardLayout.show(cardPanel, "Profile");
        } else if (returnView.equals("History")) {
            setSelectedNavButton(historyButton);
            cardLayout.show(cardPanel, "History");
        } else {
            setSelectedNavButton(dashboardButton);
            cardLayout.show(cardPanel, "Dashboard");
        }

        revalidate();
        repaint();
    }

    private void setSelectedNavButton(JButton selectedButton) {
        JButton[] buttons = {dashboardButton, profileButton, historyButton};

        ((RoundedNavButton) dashboardButton).setSelectedTab(false);
        ((RoundedNavButton) profileButton).setSelectedTab(false);
        ((RoundedNavButton) historyButton).setSelectedTab(false);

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
        dashboardPanel = new DashboardPanel(dog);
        dogProfilePanel = new DogProfilePanel(dog, this);
        recordEntryPanel = new RecordEntryPanel(dog, this);
        historyPanel = new HistoryPanel(dog, this);
        deleteRecordPanel = new DeleteRecordPanel(dog, this);

        cardPanel.removeAll();

        cardPanel.add(dashboardPanel, "Dashboard");
        cardPanel.add(dogProfilePanel, "Profile");
        cardPanel.add(recordEntryPanel, "Entry");
        cardPanel.add(historyPanel, "History");
        cardPanel.add(deleteRecordPanel, "Delete");

        // cardLayout.show(cardPanel, "Dashboard");

        revalidate();
        repaint();
    }

    private void deleteCurrentDog() {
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
            // JTextField photoPathField = new JTextField();
            JTextField photoPathField = new JTextField();
            photoPathField.setEditable(false);

            JButton choosePhotoButton = new JButton("Choose Photo");
            choosePhotoButton.addActionListener(e -> {
                JFileChooser fileChooser = new JFileChooser();
                fileChooser.setDialogTitle("Select Dog Photo");

                int choice = fileChooser.showOpenDialog(this);
                if (choice == JFileChooser.APPROVE_OPTION) {
                    java.io.File selectedFile = fileChooser.getSelectedFile();
                    photoPathField.setText(selectedFile.getAbsolutePath());
                }
            });

            JTextField sexField = new JTextField();
            JTextField birthdayField = new JTextField();
            JTextField heightField = new JTextField();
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
            // requiredGrid.add(new JLabel("Photo File Name:"));
            // requiredGrid.add(photoPathField);
            requiredGrid.add(new JLabel("Photo:"));

            JPanel photoChooserPanel = new JPanel(new BorderLayout(8, 0));
            photoChooserPanel.add(photoPathField, BorderLayout.CENTER);
            photoChooserPanel.add(choosePhotoButton, BorderLayout.EAST);

            requiredGrid.add(photoChooserPanel);

            JLabel optionalLabel = new JLabel("Optional:");
            optionalLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
            optionalLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

            JPanel optionalGrid = new JPanel(new GridLayout(3, 2, 10, 10));
            optionalGrid.setAlignmentX(Component.LEFT_ALIGNMENT);

            optionalGrid.add(new JLabel("Sex:"));
            optionalGrid.add(sexField);
            optionalGrid.add(new JLabel("Birthday:"));
            optionalGrid.add(birthdayField);
            optionalGrid.add(new JLabel("Height:"));
            optionalGrid.add(heightField);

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
            String photoPath = photoPathField.getText().trim();

            String sex = sexField.getText().trim();
            String birthday = birthdayField.getText().trim();
            String height = heightField.getText().trim();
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

    private void showEditDogDialog()
    {
        while (true)
        {
            JTextField nameField = new JTextField(dog.getDogName());
            JTextField breedField = new JTextField(dog.getBreed());
            JTextField ageField = new JTextField(String.valueOf(dog.getAge()));
            // JTextField photoPathField = new JTextField(dog.getPhotoPath());
            JTextField photoPathField = new JTextField(dog.getPhotoPath());
            photoPathField.setEditable(false);

            JButton choosePhotoButton = new JButton("Choose Photo");
            choosePhotoButton.addActionListener(e -> {
                JFileChooser fileChooser = new JFileChooser();
                fileChooser.setDialogTitle("Select Dog Photo");

                int choice = fileChooser.showOpenDialog(this);
                if (choice == JFileChooser.APPROVE_OPTION) {
                    java.io.File selectedFile = fileChooser.getSelectedFile();
                    photoPathField.setText(selectedFile.getAbsolutePath());
                }
            });

            JTextField sexField = new JTextField(dog.getSex());
            JTextField birthdayField = new JTextField(dog.getBirthday());
            JTextField heightField = new JTextField(dog.getHeight());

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

            // panel.add(new JLabel("Photo File Name:"));
            // panel.add(photoPathField);
            panel.add(new JLabel("Photo:"));

            JPanel photoChooserPanel = new JPanel(new BorderLayout(8, 0));
            photoChooserPanel.add(photoPathField, BorderLayout.CENTER);
            photoChooserPanel.add(choosePhotoButton, BorderLayout.EAST);

            panel.add(photoChooserPanel);

            panel.add(new JLabel("Sex:"));
            panel.add(sexField);

            panel.add(new JLabel("Birthday:"));
            panel.add(birthdayField);

            panel.add(new JLabel("Height:"));
            panel.add(heightField);

            panel.add(new JLabel("About:"));
            panel.add(new JScrollPane(aboutArea));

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
                dog.setPhotoPath(photoPathField.getText().trim());

                dog.setSex(sexField.getText().trim());
                dog.setBirthday(birthdayField.getText().trim());
                dog.setHeight(heightField.getText().trim());
                dog.setAbout(aboutArea.getText().trim());

                DataManager dataManager = new DataManager();
                dataManager.saveDogs(dogs);

                refreshAllPanels();
                showProfile();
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
}
