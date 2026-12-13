package ca.hccis.adoption.repositories;

import ca.hccis.adoption.entity.Animal;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Spring Data JPA repository for {@link Animal}.
 * <p>
 * The query methods below are built by Spring Data from their names.
 *
 * @author Shabnam Rohani
 */
public interface AnimalRepository extends JpaRepository<Animal, Integer> {

    /**
     * Finds the animals whose name contains the given text, ignoring capitalization.
     * Used by the search box on the animal list page.
     *
     * @param name the text to look for in the name
     * @return the matching animals, empty if there are none
     */
    List<Animal> findByNameContainingIgnoreCase(String name);

    /**
     * Finds the animals that have the same name, species and colour, ignoring
     * capitalization. Used by the "no duplicate animals" business rule.
     *
     * @param name    the animal's name
     * @param species the animal's species
     * @param colour  the animal's colour
     * @return the matching animals, empty if there are none
     */
    List<Animal> findByNameIgnoreCaseAndSpeciesIgnoreCaseAndColourIgnoreCase(
            String name, String species, String colour);
}
