package ca.hccis.adoption.graphql;

import ca.hccis.adoption.bo.AnimalBO;
import ca.hccis.adoption.entity.Animal;
import ca.hccis.adoption.repositories.AnimalRepository;
import graphql.GraphQLError;
import graphql.GraphqlErrorBuilder;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.GraphQlExceptionHandler;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.graphql.data.method.annotation.SchemaMapping;
import org.springframework.graphql.execution.ErrorType;
import org.springframework.stereotype.Controller;

import java.util.List;

/**
 * GraphQL access to the animals. Endpoint: POST {@code /graphql};
 * browser tool: {@code /graphiql}.
 *
 * @author Shabnam Rohani
 */
@Controller
public class AnimalGraphQLController {

    private final AnimalRepository repository;

    /**
     * Details for a new animal.
     *
     * @param name    the name
     * @param sex     Male or Female
     * @param species cat or dog
     * @param colour  the colour
     * @param coat    Short, Medium, Long or Bald
     * @param age     the age in years
     */
    public record AnimalInput(String name, String sex, String species, String colour, String coat, Double age) {
    }

    /**
     * Creates the controller.
     *
     * @param repository the repository used to read and write animals
     */
    public AnimalGraphQLController(AnimalRepository repository) {
        this.repository = repository;
    }

    /**
     * Gets all animals.
     *
     * @return every animal
     */
    @QueryMapping
    public List<Animal> animals() {
        return repository.findAll();
    }

    /**
     * Gets one animal.
     *
     * @param id the id
     * @return the animal, or null if there is none
     */
    @QueryMapping
    public Animal animalById(@Argument int id) {
        return repository.findById(id).orElse(null);
    }

    /**
     * Finds animals whose name contains the text.
     *
     * @param name the text to look for
     * @return the matching animals
     */
    @QueryMapping
    public List<Animal> animalsByName(@Argument String name) {
        return repository.findByNameContainingIgnoreCase(name);
    }

    /**
     * Adds an animal after checking the business rules.
     *
     * @param input the new animal
     * @return the saved animal
     * @throws IllegalArgumentException if the data is not valid
     */
    @MutationMapping
    public Animal addAnimal(@Argument AnimalInput input) {
        if (isBlank(input.name()) || isBlank(input.colour())) {
            throw new IllegalArgumentException("All fields are required.");
        }
        Animal animal = new Animal();
        animal.setId(0);
        animal.setName(input.name());
        animal.setSex(input.sex());
        animal.setSpecies(input.species());
        animal.setColour(input.colour());
        animal.setCoat(input.coat());
        animal.setAge(input.age());
        new AnimalBO().calculate(animal);
        return repository.save(animal);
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

    /**
     * Deletes an animal.
     *
     * @param id the id
     * @return true if it was deleted, false if there is no such animal
     */
    @MutationMapping
    public boolean deleteAnimal(@Argument int id) {
        if (!repository.existsById(id)) {
            return false;
        }
        repository.deleteById(id);
        return true;
    }

    /**
     * Works out the fee for the {@code adoptionFee} field.
     *
     * @param animal the animal
     * @return the fee, or null if the stored data cannot be priced
     */
    @SchemaMapping(typeName = "Animal", field = "adoptionFee")
    public Double adoptionFee(Animal animal) {
        try {
            return new AnimalBO().calculate(animal);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    /**
     * Turns invalid data into a GraphQL bad-request error.
     *
     * @param builder the error builder
     * @param ex      the problem
     * @return the error
     */
    @GraphQlExceptionHandler
    public GraphQLError handle(GraphqlErrorBuilder<?> builder, IllegalArgumentException ex) {
        return builder.errorType(ErrorType.BAD_REQUEST).message(ex.getMessage()).build();
    }
}
