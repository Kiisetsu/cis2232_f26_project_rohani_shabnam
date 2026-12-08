package ca.hccis.adoption.controllers;

import ca.hccis.adoption.bo.AnimalBO;
import ca.hccis.adoption.entity.Animal;
import ca.hccis.adoption.repositories.AnimalRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/animals")
public class AnimalRestController {

    private final AnimalRepository repository;

    public AnimalRestController(AnimalRepository repository) {
        this.repository = repository;
    }

    //GET all -> 200
    @GetMapping
    public List<Animal> getAll() {
        return repository.findAll();
    }

    //GET one -> 200, or 404 if it doesn't exist
    @GetMapping("/{id}")
    public ResponseEntity<Animal> getOne(@PathVariable int id) {
        return repository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    //DELETE -> 204, or 404 if it doesn't exist
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable int id) {
        if (!repository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        repository.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    //POST -> 201 with Location header, or 400 with a message if the data is invalid
    @PostMapping
    public ResponseEntity<?> add(@RequestBody Animal animal) {
        try {
            validate(animal);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
        Animal saved = repository.save(animal);
        return ResponseEntity.created(URI.create("/api/animals/" + saved.getId())).body(saved);
    }

    private void validate(Animal a) {
        if (isBlank(a.getName()) || isBlank(a.getColour()) || isBlank(a.getSex())
                || isBlank(a.getSpecies()) || isBlank(a.getCoat())) {
            throw new IllegalArgumentException("All fields are required.");
        }
        //Throws IllegalArgumentException for bad sex, species, coat or age range
        new AnimalBO().calculate(a);
    }

    private boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }
}
