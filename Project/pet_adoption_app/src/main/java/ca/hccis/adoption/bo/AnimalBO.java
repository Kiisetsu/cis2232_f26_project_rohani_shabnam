package ca.hccis.adoption.bo;

import ca.hccis.adoption.entity.Animal;

/**
 * Business object that holds the business rules for animals.
 * <p>
 * This is the single place where the adoption fee is calculated.
 * {@link Animal#calculate()}, the web controllers and the REST service all use it.
 *
 * @author Shabnam Rohani
 */
public class AnimalBO {

    /**
     * Calculates the adoption fee for an animal.
     * <p>
     * Fee = (speciesCost + coatCost) * ageRate
     * <p>
     * Species costs: Cat = 200, Dog = 500.
     * <p>
     * Coat costs: Short = 50, Medium = 100, Long = 150, Bald = 200.
     * <p>
     * Age rates: Young = 1.5, Adult = 1.0, Senior = 0.5, Geriatric = 0.25.
     * <ul>
     *   <li>Cats: young 0 to under 1, adult 1 to under 8, senior 8 to under 15,
     *       geriatric 15 to 20 (inclusive).</li>
     *   <li>Dogs: young 0 to under 1, adult 1 to under 7, senior 7 to under 12,
     *       geriatric 12 to 15 (inclusive).</li>
     * </ul>
     *
     * @param animal the animal being calculated
     * @return the animal's adoption fee
     * @throws IllegalArgumentException if the sex, species, coat or age is not valid
     */
    public double calculate(Animal animal) {
        double speciesCost;
        double ageRate;
        double age = animal.getAge();

        if (!isValidSex(animal.getSex())) {
            throw new IllegalArgumentException("Sex must be Male, Female, M or F.");
        }

        if ("cat".equalsIgnoreCase(animal.getSpecies())) {
            speciesCost = 200;
            if (age >= 0 && age < 1) {
                ageRate = 1.5;
            } else if (age >= 1 && age < 8) {
                ageRate = 1.0;
            } else if (age >= 8 && age < 15) {
                ageRate = 0.5;
            } else if (age >= 15 && age <= 20) {
                ageRate = 0.25;
            } else {
                throw new IllegalArgumentException("Cat age must be between 0 and 20.");
            }
        } else if ("dog".equalsIgnoreCase(animal.getSpecies())) {
            speciesCost = 500;
            if (age >= 0 && age < 1) {
                ageRate = 1.5;
            } else if (age >= 1 && age < 7) {
                ageRate = 1.0;
            } else if (age >= 7 && age < 12) {
                ageRate = 0.5;
            } else if (age >= 12 && age <= 15) {
                ageRate = 0.25;
            } else {
                throw new IllegalArgumentException("Dog age must be between 0 and 15.");
            }
        } else {
            throw new IllegalArgumentException("Species must be cat or dog.");
        }

        double coatCost;
        if ("short".equalsIgnoreCase(animal.getCoat())) {
            coatCost = 50;
        } else if ("medium".equalsIgnoreCase(animal.getCoat())) {
            coatCost = 100;
        } else if ("long".equalsIgnoreCase(animal.getCoat())) {
            coatCost = 150;
        } else if ("bald".equalsIgnoreCase(animal.getCoat())) {
            coatCost = 200;
        } else {
            throw new IllegalArgumentException("Coat must be short, medium, long or bald.");
        }

        return (speciesCost + coatCost) * ageRate;
    }

    /**
     * Checks whether a sex value is accepted by the business rules.
     *
     * @param sex the value to check
     * @return true for Male, Female, M or F in any capitalization, otherwise false
     */
    public static boolean isValidSex(String sex) {
        return "male".equalsIgnoreCase(sex) || "female".equalsIgnoreCase(sex)
                || "m".equalsIgnoreCase(sex) || "f".equalsIgnoreCase(sex);
    }
}
