/*
* @author Ryan Gordon
* @version 04/02/2026
*   This class should:
*       Allow users the ability to Add a dog if one is not already added (first time users)
*       Save their dog data and load it afterward, when starting the app
* */

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;

public class AddDogPanel extends JPanel {

    private JFrame parentFrame;
    private DataManager dataManager;

    private JTextField nameField;
    private JTextField breedField;
    private JTextField ageField;
    private JTextField photoPathField;

    private JTextField sexField;
    private JTextField birthdayField;
    private JTextField heightField;
    private JTextArea aboutArea;

    private ArrayList<Dog> dogs;

    public AddDogPanel(JFrame parentFrame, DataManager dataManager, ArrayList<Dog> dogs) {
        this.parentFrame = parentFrame;
        this.dataManager = dataManager;
        this.dogs = dogs;

        setLayout(new BorderLayout());
        setBackground(new Color(245, 247, 250));
        setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));

        buildPanel();
    }

    private void buildPanel() {
        JLabel titleLabel = new JLabel("Add Your First Dog");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);

        nameField = new JTextField();
        breedField = new JTextField();
        ageField = new JTextField();
        photoPathField = new JTextField();

        sexField = new JTextField();
        birthdayField = new JTextField();
        heightField = new JTextField();

        aboutArea = new JTextArea(4, 20);
        aboutArea.setLineWrap(true);
        aboutArea.setWrapStyleWord(true);

        JPanel formPanel = new JPanel(new GridLayout(8, 2, 12, 12));
        formPanel.setOpaque(false);
        formPanel.setBorder(BorderFactory.createEmptyBorder(25, 40, 25, 40));

        formPanel.add(new JLabel("Dog Name:"));
        formPanel.add(nameField);

        formPanel.add(new JLabel("Breed:"));
        formPanel.add(breedField);

        formPanel.add(new JLabel("Age:"));
        formPanel.add(ageField);

        formPanel.add(new JLabel("Photo File Name:"));
        formPanel.add(photoPathField);

        formPanel.add(new JLabel("Sex (Optional):"));
        formPanel.add(sexField);

        formPanel.add(new JLabel("Birthday (Optional):"));
        formPanel.add(birthdayField);

        formPanel.add(new JLabel("Height (Optional):"));
        formPanel.add(heightField);

        formPanel.add(new JLabel("About (Optional):"));
        formPanel.add(new JScrollPane(aboutArea));

        JButton saveButton = new JButton("Save Dog");
        saveButton.setFont(new Font("Segoe UI", Font.BOLD, 16));
        saveButton.addActionListener(e -> saveDog());

        JPanel buttonPanel = new JPanel();
        buttonPanel.setOpaque(false);
        buttonPanel.add(saveButton);

        add(titleLabel, BorderLayout.NORTH);
        add(formPanel, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);
    }

    private void saveDog() {
        String dogName = nameField.getText().trim();
        String breed = breedField.getText().trim();
        String ageText = ageField.getText().trim();
        String photoPath = photoPathField.getText().trim();

        String sex = sexField.getText().trim();
        String birthday = birthdayField.getText().trim();
        String height = heightField.getText().trim();
        String about = aboutArea.getText().trim();

        if (dogName.isEmpty() || breed.isEmpty() || ageText.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please fill out Dog Name, Breed, and Age before saving."
            );
            return;
        }

        int age;
        try {
            age = Integer.parseInt(ageText);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Age must be a valid whole number."
            );
            return;
        }

        if (age < 0) {
            JOptionPane.showMessageDialog(
                    this,
                    "Age cannot be negative."
            );
            return;
        }

        Dog newDog = new Dog(dogName, breed, age, photoPath, sex, birthday, height, about);
        dogs.add(newDog);
        dataManager.saveDogs(dogs);

        parentFrame.dispose();
        new PawMetricsFrame(dogs, newDog);
    }
}
