package ca.hccis.adoption.controllers;

import ca.hccis.adoption.entity.Animal;

import java.util.ArrayList;
import java.util.Scanner;
import java.util.concurrent.atomic.AtomicInteger;
import javax.swing.JOptionPane;

/**
 * The original console and dialog version of the Pet Adoption App (CIS2232).
 * <p>
 * It lets the user add animals and shows the adoption fee for each one. Animals are
 * entered from a text menu in the console and from dialog boxes at the same time, each
 * in its own thread, and are saved to a file with {@link FileManager}.
 * The web version of the application starts from {@code PetAdoptionApplication}.
 *
 * @author Shabnam Rohani
 */
public class Controller {

    private static AtomicInteger animalCount;
    private static final Object LOCK = new Object();

    public static final String EXIT = "X";

    public static final String MENU =
            "\nA) Add\n"
                    + "V) View\n"
                    + "X) Exit\n"
                    + "Enter your choice: ";

    /**
     * Loads the saved animals and starts the console thread and the dialog thread.
     *
     * @param args the command line arguments (not used)
     */
    public static void main(String[] args) {

        FileManager.createDirectory();

        Scanner scanner = new Scanner(System.in);

        ArrayList<Animal> animals = FileManager.loadAnimals();

        animalCount = new AtomicInteger(animals.size());

        System.out.println("Starting animal count: " + animalCount.get());

        Thread consoleThread = new Thread(() -> runConsole(scanner, animals), "Console Thread");
        Thread dialogThread = new Thread(() -> runDialog(animals), "DialogThread");
        consoleThread.start();
        dialogThread.start();

        try {
            consoleThread.join();
            dialogThread.join();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } finally {
            scanner.close();
        }
    }

    /**
     * Asks for animals one value at a time in dialog boxes until the user cancels.
     *
     * @param animals the list the new animals are added to
     */
    private static void runDialog(ArrayList<Animal> animals) {

        while (true) {
            try {
                String input = JOptionPane.showInputDialog(null, "Enter animal ID (Cancel to stop):",
                        "Add Animal", JOptionPane.QUESTION_MESSAGE);

                if (input == null) {
                    break;
                }

                int id = Integer.parseInt(input.trim());

                String name = JOptionPane.showInputDialog("Enter animal name:");
                if (name == null) {
                    break;
                }

                String sex = JOptionPane.showInputDialog("Enter animal sex:");
                if (sex == null) {
                    break;
                }

                String species = JOptionPane.showInputDialog("Enter animal species:");
                if (species == null) {
                    break;
                }

                String colour = JOptionPane.showInputDialog("Enter animal colour:");
                if (colour == null) {
                    break;
                }

                String coat = JOptionPane.showInputDialog("Enter animal coat:");
                if (coat == null) {
                    break;
                }

                String ageInput = JOptionPane.showInputDialog("Enter animal age:");
                if (ageInput == null) {
                    break;
                }

                double age = Double.parseDouble(ageInput.trim());

                Animal animal = new Animal(id, name, sex, species, colour, coat, age);

                double adoptionFee = animal.calculate();

                synchronized (LOCK) {
                    animals.add(animal);
                    FileManager.saveAnimals(animals);

                    int total = animalCount.incrementAndGet();

                    System.out.println("Animal added through dialog thread");
                    System.out.println(animal);
                    System.out.println("Adoption fee: " + adoptionFee);
                    System.out.println("Total Animals: " + total);
                }
                JOptionPane.showMessageDialog(null, "Animal added successfully!\n" + animal
                        + "\nAdoption fee: " + adoptionFee + "\nTotal animals: " + animalCount.get());
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(null, "Invalid number. Please enter a valid ID and age.",
                        "Input Error", JOptionPane.ERROR_MESSAGE);
            } catch (IllegalArgumentException e) {
                JOptionPane.showMessageDialog(null, e.getMessage(),
                        "Input Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    /**
     * Shows the text menu and runs the user's choices until the user exits.
     *
     * @param scanner the console input
     * @param animals the list of animals
     */
    private static void runConsole(Scanner scanner, ArrayList<Animal> animals) {
        String choice;

        do {
            System.out.print(MENU);
            choice = scanner.nextLine().trim().toUpperCase();

            try {
                switch (choice) {

                    case "A":
                        addAnimal(scanner, animals);
                        break;

                    case "V":
                        viewAnimals(animals);
                        break;

                    case "X":
                        System.out.println("Goodbye!");
                        break;

                    default:
                        System.out.println("Invalid choice.");
                }
            } catch (NumberFormatException e) {
                System.out.println("Invalid number. Please enter a valid ID and age.");
            } catch (IllegalArgumentException e) {
                System.out.println("The animal was not added: " + e.getMessage());
            }

        } while (!choice.equals(EXIT));
    }

    /**
     * Asks for the values of one animal in the console, then adds and saves it.
     * Nothing is added if a value is not valid.
     *
     * @param scanner the console input
     * @param animals the list the new animal is added to
     * @throws NumberFormatException    if the id or age is not a number
     * @throws IllegalArgumentException if the sex, species, coat or age is not valid
     */
    public static void addAnimal(Scanner scanner, ArrayList<Animal> animals) {

        System.out.print("Enter animal ID: ");
        int id = Integer.parseInt(scanner.nextLine().trim());

        System.out.print("Enter animal name: ");
        String name = scanner.nextLine();

        System.out.print("Enter animal sex: ");
        String sex = scanner.nextLine();

        System.out.print("Enter animal species: ");
        String species = scanner.nextLine();

        System.out.print("Enter animal colour: ");
        String colour = scanner.nextLine();

        System.out.print("Enter animal coat: ");
        String coat = scanner.nextLine();

        System.out.print("Enter animal age: ");
        double age = Double.parseDouble(scanner.nextLine().trim());

        Animal animal = new Animal(id, name, sex, species, colour, coat, age);

        double adoptionFee = animal.calculate();

        synchronized (LOCK) {
            animals.add(animal);
            FileManager.saveAnimals(animals);
            int total = animalCount.incrementAndGet();

            System.out.println("Animal added successfully.");
            System.out.println(animal);
            System.out.println("Adoption fee: " + adoptionFee);
            System.out.println("Total Animals: " + total);
        }
    }

    /**
     * Prints every animal to the console.
     *
     * @param animals the animals to print
     */
    public static void viewAnimals(ArrayList<Animal> animals) {

        synchronized (LOCK) {
            if (animals.isEmpty()) {
                System.out.println("No animals have been added.");
                return;
            }

            System.out.println("\nAnimals:");

            for (Animal animal : animals) {
                System.out.println(animal);
            }
        }
    }
}
