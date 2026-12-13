package bo;

import ca.hccis.adoption.bo.AnimalBO;
import ca.hccis.adoption.entity.Animal;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Unit tests for the adoption fee calculation in {@link AnimalBO}.
 *
 * @author Shabnam Rohani
 */
public class AnimalBOTest {

    /**
     * Tests the calculate method for a young cat with a short coat.
     * Fee = (200 + 50) * 1.5 = 375.
     */
    @Test
    void testCalculateYoungCat() {
        Animal animal = new Animal(1, "Whiskers", "Female", "Cat", "Black", "Short", 0.5);

        double result = new AnimalBO().calculate(animal);

        assertEquals(375.0, result, 0.001);
    }

    /**
     * Tests the calculate method for an adult dog with a long coat.
     * Fee = (500 + 150) * 1 = 650.
     */
    @Test
    void testCalculateAdultDog() {
        Animal animal = new Animal(2, "Buddy", "Male", "Dog", "Brown", "Long", 5);

        double result = new AnimalBO().calculate(animal);

        assertEquals(650.0, result, 0.001);
    }
}
