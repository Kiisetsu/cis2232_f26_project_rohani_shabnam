package ca.hccis.adoption.entity;

import ca.hccis.adoption.bo.AnimalBO;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * An animal that is available for adoption.
 * <p>
 * The adoption fee is not stored. It is calculated from the species, coat and age
 * by {@link AnimalBO#calculate(Animal)}.
 *
 * @author Shabnam Rohani
 */
@Entity
@Table(name = "Animal")
public class Animal {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @NotBlank(message = "Name is required")
    @Size(max = 50, message = "Name can be at most 50 characters")
    private String name;

    @NotBlank(message = "Sex is required")
    @Pattern(regexp = "(?i)^(male|female|m|f)$", message = "Sex must be Male or Female (M or F)")
    private String sex;

    @NotBlank(message = "Species is required")
    @Pattern(regexp = "(?i)^(cat|dog)$", message = "Species must be Cat or Dog")
    private String species;

    @NotBlank(message = "Colour is required")
    @Size(max = 30, message = "Colour can be at most 30 characters")
    private String colour;

    @NotBlank(message = "Coat is required")
    @Pattern(regexp = "(?i)^(short|medium|long|bald)$", message = "Coat must be Short, Medium, Long or Bald")
    private String coat;

    @DecimalMin(value = "0.0", message = "Age cannot be negative")
    @DecimalMax(value = "20.0", message = "Age cannot be more than 20")
    private double age;

    /**
     * Creates an empty animal. Required by JPA and by Spring when binding the form.
     */
    public Animal() {
    }

    /**
     * Creates an animal with all of its values.
     *
     * @param id      the unique id (0 for an animal that has not been saved yet)
     * @param name    the animal's name
     * @param sex     the animal's sex (Male, Female, M or F)
     * @param species the animal's species (Cat or Dog)
     * @param colour  the primary colour or pattern of the coat
     * @param coat    the length of the fur (Short, Medium, Long or Bald)
     * @param age     the age in years, decimals allowed
     */
    public Animal(int id, String name, String sex, String species,
                  String colour, String coat, double age) {
        this.id = id;
        this.name = name;
        this.sex = sex;
        this.species = species;
        this.colour = colour;
        this.coat = coat;
        this.age = age;
    }

    /**
     * Gets the id.
     *
     * @return the unique id of the animal
     */
    public int getId() {
        return id;
    }

    /**
     * Sets the id.
     *
     * @param id the unique id of the animal
     */
    public void setId(int id) {
        this.id = id;
    }

    /**
     * Gets the name.
     *
     * @return the animal's name
     */
    public String getName() {
        return name;
    }

    /**
     * Sets the name.
     *
     * @param name the animal's name
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * Gets the sex.
     *
     * @return the animal's sex
     */
    public String getSex() {
        return sex;
    }

    /**
     * Sets the sex.
     *
     * @param sex the animal's sex
     */
    public void setSex(String sex) {
        this.sex = sex;
    }

    /**
     * Gets the species.
     *
     * @return the animal's species
     */
    public String getSpecies() {
        return species;
    }

    /**
     * Sets the species.
     *
     * @param species the animal's species
     */
    public void setSpecies(String species) {
        this.species = species;
    }

    /**
     * Gets the colour.
     *
     * @return the primary colour or pattern of the coat
     */
    public String getColour() {
        return colour;
    }

    /**
     * Sets the colour.
     *
     * @param colour the primary colour or pattern of the coat
     */
    public void setColour(String colour) {
        this.colour = colour;
    }

    /**
     * Gets the coat.
     *
     * @return the length of the animal's fur
     */
    public String getCoat() {
        return coat;
    }

    /**
     * Sets the coat.
     *
     * @param coat the length of the animal's fur
     */
    public void setCoat(String coat) {
        this.coat = coat;
    }

    /**
     * Gets the age.
     *
     * @return the age in years
     */
    public double getAge() {
        return age;
    }

    /**
     * Sets the age.
     *
     * @param age the age in years
     */
    public void setAge(double age) {
        this.age = age;
    }

    /**
     * Calculates the adoption fee for this animal.
     *
     * @return the adoption fee
     * @throws IllegalArgumentException if the sex, species, coat or age is not valid
     * @see AnimalBO#calculate(Animal)
     */
    public double calculate() {
        return new AnimalBO().calculate(this);
    }

    /**
     * Gets a one-line description of the animal.
     *
     * @return the animal's values as text
     */
    @Override
    public String toString() {
        return "ID: " + id
                + ", Name: " + name
                + ", Sex: " + sex
                + ", Species: " + species
                + ", Colour: " + colour
                + ", Coat: " + coat
                + ", Age: " + age;
    }
}
