/*
 * @author Ryan Gordon
 * @version 03/28/2026
 *   This class should:
 *
 * */

import java.io.*;
import java.util.ArrayList;

public class DataManager {
    private static final String FILE_NAME = "dogData.ser";

    public void saveDogs(ArrayList<Dog> dogs)
    {
        try
        {
            ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(FILE_NAME));
            out.writeObject(dogs);
            out.close();
            System.out.println("Dog data saved successfully.");
        }
        catch (IOException e)
        {
            e.printStackTrace();
        }
    }

    public ArrayList<Dog> loadDogs()
    {
        try
        {
            ObjectInputStream in = new ObjectInputStream(new FileInputStream(FILE_NAME));
            ArrayList<Dog> dogs = (ArrayList<Dog>) in.readObject();
            in.close();
            System.out.println("Dog data loaded successfully.");
            return dogs;
        }
        catch (IOException | ClassNotFoundException e)
        {
            System.out.println("No saved dog data found. Starting with empty dog list.");
            return new ArrayList<>();
        }
    }
}
