package ca.hccis.adoption.controllers;

import ca.hccis.adoption.bo.AnimalBO;
import ca.hccis.adoption.entity.Animal;
import ca.hccis.adoption.repositories.AnimalRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;
import java.util.Map;

/**
 * REST service that gives access to the animals as JSON.
 * <p>
 * Base path: {@code /api/animals}
 * <ul>
 *   <li>GET {@code /api/animals} - get all (200)</li>
 *   <li>GET {@code /api/animals/{id}} - get one (200, or 404 if it does not exist)</li>
 *   <li>DELETE {@code /api/animals/{id}} - delete (204, or 404 if it does not exist)</li>
 *   <li>POST {@code /api/animals} - add (201, or 400 if the data is not valid)</li>
 * </ul>
 * Adding and deleting need a JWT (see {@link AuthRestController}).
 *
 * @author Shabnam Rohani
 */
@RestController
@RequestMapping("/api/animals")
@Tag(name = "Animals", description = "Get, add and delete animals. Get all, add and delete need a JWT.")
public class AnimalRestController {

    private final AnimalRepository repository;

    /**
     * Creates the service.
     *
     * @param repository the repository used to read and write animals
     */
    public AnimalRestController(AnimalRepository repository) {
        this.repository = repository;
    }

    /**
     * Gets all of the animals.
     *
     * @return every animal, with status 200
     */
    @GetMapping
    @Operation(summary = "Get all animals", description = "Needs a JWT. Returns 200, or 401 without a valid token.",
            security = @SecurityRequirement(name = "bearerAuth"))
    public List<Animal> getAll() {
        return repository.findAll();
    }

    /**
     * Gets one animal.
     *
     * @param id the id of the animal
     * @return the animal with status 200, or status 404 if there is no such animal
     */
    @GetMapping("/{id}")
    @Operation(summary = "Get one animal", description = "Returns 404 if the id does not exist.")
    public ResponseEntity<Animal> getOne(@PathVariable int id) {
        return repository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Deletes one animal.
     *
     * @param id the id of the animal
     * @return status 204 when deleted, or status 404 if there is no such animal
     */
    @DeleteMapping("/{id}")
    @Operation(summary = "Delete an animal", description = "Needs a JWT. Returns 204, 401 without a valid token, or 404.",
            security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<Void> delete(@PathVariable int id) {
        if (!repository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        repository.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * Adds a new animal. Any id in the request is ignored, so an existing animal
     * can never be overwritten by a POST.
     *
     * @param animal the animal to add
     * @return status 201 with the saved animal and its location, or status 400 with an
     *         error message if the data is not valid
     */
    @PostMapping
    @Operation(summary = "Add an animal", description = "Needs a JWT. Returns 201, 400 for invalid data, or 401 without a valid token.",
            security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<?> add(@Valid @RequestBody Animal animal) {
        try {
            validate(animal);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
        animal.setId(0);
        Animal saved = repository.save(animal);
        return ResponseEntity.created(URI.create("/api/animals/" + saved.getId())).body(saved);
    }

    /**
     * Checks that every field has a value and that the business rules are met.
     *
     * @param animal the animal to check
     * @throws IllegalArgumentException if the animal is not valid
     */
    private void validate(Animal animal) {
        if (isBlank(animal.getName()) || isBlank(animal.getColour()) || isBlank(animal.getSex())
                || isBlank(animal.getSpecies()) || isBlank(animal.getCoat())) {
            throw new IllegalArgumentException("All fields are required.");
        }
        // Throws IllegalArgumentException for a bad sex, species, coat or age range.
        new AnimalBO().calculate(animal);
    }

    /**
     * Checks whether text is missing.
     *
     * @param text the text to check
     * @return true if the text is null or only spaces
     */
    private boolean isBlank(String text) {
        return text == null || text.trim().isEmpty();
    }
}
