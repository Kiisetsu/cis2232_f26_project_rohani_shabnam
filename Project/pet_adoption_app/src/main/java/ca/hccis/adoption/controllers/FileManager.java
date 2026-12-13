package ca.hccis.adoption.controllers;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import ca.hccis.adoption.entity.Animal;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.lang.reflect.Type;
import java.util.ArrayList;

/**
 * Saves and loads the animals of the console version of the application as a JSON file.
 *
 * @author Shabnam Rohani
 */
public class FileManager {

    public static final String DIRECTORY = "C:\\cis2232";
    public static final String FILE = DIRECTORY + "\\data_rohani_shabnam.json";
    private static final Object FILE_LOCK = new Object();

    /**
     * Creates the data folder if it does not exist yet.
     */
    public static void createDirectory() {

        File directory = new File(DIRECTORY);

        if (!directory.exists() && !directory.mkdirs()) {
            System.out.println("Directory could not be created.");
        }
    }

    /**
     * Writes the animals to the JSON file, replacing what was there.
     *
     * @param animals the animals to save
     */
    public static void saveAnimals(ArrayList<Animal> animals) {

        synchronized (FILE_LOCK) {
            createDirectory();

            Gson gson = new GsonBuilder()
                    .setPrettyPrinting()
                    .create();

            try (FileWriter writer = new FileWriter(FILE)) {

                gson.toJson(animals, writer);

            } catch (IOException e) {

                System.out.println("Error saving file: " + e.getMessage());
            }
        }
    }

    /**
     * Reads the animals from the JSON file.
     *
     * @return the saved animals, or an empty list if there is no file or it cannot be read
     */
    public static ArrayList<Animal> loadAnimals() {

        synchronized (FILE_LOCK) {
            createDirectory();

            Gson gson = new Gson();
            File file = new File(FILE);

            if (!file.exists()) {
                return new ArrayList<>();
            }

            try (FileReader reader = new FileReader(FILE)) {

                Type type = new TypeToken<ArrayList<Animal>>() { }.getType();

                ArrayList<Animal> animals = gson.fromJson(reader, type);

                if (animals == null) {
                    return new ArrayList<>();
                }

                return animals;

            } catch (IOException e) {

                System.out.println("Error reading file: " + e.getMessage());
                return new ArrayList<>();
            }
        }
    }
}
