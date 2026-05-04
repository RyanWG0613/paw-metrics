/*
 * @author Ryan Gordon
 * @version 03/24/2026
 *   This class should:
 *      Contain the main method
 *      Launch the app
 * */

import javax.swing.*;
import java.util.ArrayList;

public class PawMetricsApp {

    public static void main(String[] args) {

        DataManager dataManager = new DataManager();
        ArrayList<Dog> dogs = dataManager.loadDogs();

        if (dogs.isEmpty())
        {
            JFrame addDogFrame = new JFrame("Add Your First Dog");
            addDogFrame.setSize(500, 400);
            addDogFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            addDogFrame.setLocationRelativeTo(null);

            AddDogPanel addDogPanel = new AddDogPanel(addDogFrame, dataManager, dogs);
            addDogFrame.add(addDogPanel);

            addDogFrame.setVisible(true);
        }
        else
        {
            new PawMetricsFrame(dogs, dogs.get(0));
        }
    }
}
