package ca.hccis.adoption.controllers;

import ca.hccis.adoption.bo.AnimalBO;
import ca.hccis.adoption.entity.Animal;
import ca.hccis.adoption.repositories.AnimalRepository;
import jakarta.validation.Valid;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Handles the web pages for listing, searching, adding, updating and deleting animals.
 * <p>
 * Field validation is done by Spring Validation (the annotations on {@link Animal}).
 * The business rules that Spring Validation cannot express are checked in
 * {@link #checkBusinessRules(Animal, BindingResult)}.
 *
 * @author Shabnam Rohani
 */
@org.springframework.stereotype.Controller
public class AnimalController {

    private final AnimalRepository repository;

    /**
     * Creates the controller.
     *
     * @param repository the repository used to read and write animals
     */
    public AnimalController(AnimalRepository repository) {
        this.repository = repository;
    }

    /**
     * Supplies the species choices for the form drop-down.
     *
     * @return the species that can be adopted
     */
    @ModelAttribute("speciesOptions")
    public List<String> speciesOptions() {
        return List.of("Cat", "Dog");
    }

    /**
     * Supplies the coat choices for the form drop-down.
     *
     * @return the coat lengths
     */
    @ModelAttribute("coatOptions")
    public List<String> coatOptions() {
        return List.of("Short", "Medium", "Long", "Bald");
    }

    /**
     * Supplies the sex choices for the form drop-down.
     *
     * @return the sex choices
     */
    @ModelAttribute("sexOptions")
    public List<String> sexOptions() {
        return List.of("Male", "Female");
    }

    /**
     * Shows the list of animals with each adoption fee and the total of the fees.
     *
     * @param search text to look for in the animal's name, empty to show every animal
     * @param model  the model passed to the view
     * @return the name of the list view
     */
    @GetMapping("/animals")
    public String list(@RequestParam(defaultValue = "") String search, Model model) {
        String term = search.trim();
        List<Animal> animals = term.isEmpty()
                ? repository.findAll()
                : repository.findByNameContainingIgnoreCase(term);

        Map<Integer, Double> fees = new HashMap<>();
        double total = 0;
        for (Animal animal : animals) {
            try {
                double fee = animal.calculate();
                fees.put(animal.getId(), fee);
                total += fee;
            } catch (IllegalArgumentException e) {
                // The animal has invalid data, so it is listed without a fee.
            }
        }

        model.addAttribute("animals", animals);
        model.addAttribute("fees", fees);
        model.addAttribute("totalFees", total);
        model.addAttribute("search", term);
        return "animals/animalList";
    }

    /**
     * Shows a blank form for adding an animal.
     *
     * @param model the model passed to the view
     * @return the name of the form view
     */
    @GetMapping("/animals/add")
    public String add(Model model) {
        model.addAttribute("animal", new Animal());
        model.addAttribute("formTitle", "Add Animal");
        return "animals/animalForm";
    }

    /**
     * Shows the form filled in with an existing animal so it can be updated.
     *
     * @param id       the id of the animal to update
     * @param model    the model passed to the view
     * @param redirect used to pass a message back to the list page
     * @return the form view, or a redirect to the list if the animal does not exist
     */
    @GetMapping("/animals/edit/{id}")
    public String edit(@PathVariable int id, Model model, RedirectAttributes redirect) {
        Optional<Animal> animal = repository.findById(id);
        if (animal.isEmpty()) {
            redirect.addFlashAttribute("error", "Animal " + id + " was not found.");
            return "redirect:/animals";
        }
        model.addAttribute("animal", animal.get());
        model.addAttribute("formTitle", "Update Animal");
        return "animals/animalForm";
    }

    /**
     * Saves an animal. Used by both the add and the update form.
     * <p>
     * The animal is checked by Spring Validation first and by the business rules second.
     * If anything is wrong the form is shown again with the error messages.
     *
     * @param animal   the animal from the form
     * @param result   the validation result
     * @param model    the model passed to the view
     * @param redirect used to pass a message back to the list page
     * @return the form view if there are errors, otherwise a redirect to the list
     */
    @PostMapping("/animals/save")
    public String save(@Valid @ModelAttribute("animal") Animal animal,
                       BindingResult result,
                       Model model,
                       RedirectAttributes redirect) {

        if (!result.hasErrors()) {
            animal.setName(animal.getName().trim());
            animal.setColour(animal.getColour().trim());
            checkBusinessRules(animal, result);
        }

        if (result.hasErrors()) {
            model.addAttribute("formTitle", animal.getId() == 0 ? "Add Animal" : "Update Animal");
            return "animals/animalForm";
        }

        animal.setSex(normalizeSex(animal.getSex()));
        animal.setSpecies(capitalize(animal.getSpecies()));
        animal.setCoat(capitalize(animal.getCoat()));

        boolean isNew = animal.getId() == 0;
        repository.save(animal);
        redirect.addFlashAttribute("message",
                "Animal " + animal.getName() + (isNew ? " added." : " updated."));
        return "redirect:/animals";
    }

    /**
     * Deletes an animal.
     *
     * @param id       the id of the animal to delete
     * @param redirect used to pass a message back to the list page
     * @return a redirect to the list
     */
    @PostMapping("/animals/delete/{id}")
    public String delete(@PathVariable int id, RedirectAttributes redirect) {
        if (repository.existsById(id)) {
            repository.deleteById(id);
            redirect.addFlashAttribute("message", "Animal deleted.");
        } else {
            redirect.addFlashAttribute("error", "Animal " + id + " was not found.");
        }
        return "redirect:/animals";
    }

    /**
     * Checks the business rules that Spring Validation cannot express.
     * <ul>
     *   <li>The age must be allowed for the species (cats 0 to 20, dogs 0 to 15).</li>
     *   <li>There cannot be two animals with the same name, species and colour.</li>
     * </ul>
     * Each broken rule is added to the result as a field error.
     *
     * @param animal the animal to check, already trimmed and field-validated
     * @param result the result that receives the error messages
     */
    private void checkBusinessRules(Animal animal, BindingResult result) {
        // Rule 1: the age limit depends on the species. AnimalBO holds the rule.
        try {
            new AnimalBO().calculate(animal);
        } catch (IllegalArgumentException e) {
            result.rejectValue("age", "business.age", e.getMessage());
        }

        // Rule 2: no duplicates. An animal being updated does not clash with itself.
        boolean duplicate = repository
                .findByNameIgnoreCaseAndSpeciesIgnoreCaseAndColourIgnoreCase(
                        animal.getName(), animal.getSpecies(), animal.getColour())
                .stream()
                .anyMatch(other -> other.getId() != animal.getId());
        if (duplicate) {
            result.rejectValue("name", "business.duplicate",
                    "An animal with this name, species and colour already exists");
        }
    }

    /**
     * Turns M, F, male or female in any capitalization into Male or Female.
     *
     * @param sex the sex entered by the user
     * @return Male or Female
     */
    private String normalizeSex(String sex) {
        return sex.trim().toLowerCase().startsWith("m") ? "Male" : "Female";
    }

    /**
     * Gives text a capital first letter and lower case for the rest.
     *
     * @param text the text to change
     * @return the text, for example "dog" becomes "Dog"
     */
    private String capitalize(String text) {
        String trimmed = text.trim().toLowerCase();
        return trimmed.substring(0, 1).toUpperCase() + trimmed.substring(1);
    }
}
