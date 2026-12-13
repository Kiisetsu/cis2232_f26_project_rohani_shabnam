package controllers;

import ca.hccis.adoption.controllers.AnimalRestController;
import ca.hccis.adoption.entity.Animal;
import ca.hccis.adoption.repositories.AnimalRepository;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Unit tests for the REST service in {@link AnimalRestController}.
 * The repository is replaced by a mock so no database is needed.
 *
 * @author Shabnam Rohani
 */
class AnimalRestControllerTest {

    private final AnimalRepository repository = Mockito.mock(AnimalRepository.class);
    private final AnimalRestController controller = new AnimalRestController(repository);

    /**
     * Posting an animal with a species that is not supported must return status 400.
     */
    @Test
    void addWithInvalidSpeciesReturns400() {
        Animal bird = new Animal(0, "Tweety", "Female", "Bird", "Yellow", "Short", 2);

        assertEquals(400, controller.add(bird).getStatusCode().value());
    }

    /**
     * Asking for an id that does not exist must return status 404.
     */
    @Test
    void getOneWithUnknownIdReturns404() {
        Mockito.when(repository.findById(99)).thenReturn(Optional.empty());

        assertEquals(404, controller.getOne(99).getStatusCode().value());
    }
}
