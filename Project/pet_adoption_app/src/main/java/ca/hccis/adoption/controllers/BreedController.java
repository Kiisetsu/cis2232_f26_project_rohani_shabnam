package ca.hccis.adoption.controllers;

import ca.hccis.adoption.entity.Breed;
import ca.hccis.adoption.service.BreedApiService;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * Shows dog breed information that comes from TheDogAPI.
 *
 * @author Shabnam Rohani
 */
@org.springframework.stereotype.Controller
public class BreedController {

    private final BreedApiService service;

    /**
     * Creates the controller.
     *
     * @param service the service that calls the API
     */
    public BreedController(BreedApiService service) {
        this.service = service;
    }

    /**
     * Shows the breeds, optionally only the ones whose name contains the search text.
     *
     * @param q     text to look for in the breed name, empty to show every breed
     * @param model the model passed to the view
     * @return the name of the breed list view
     */
    @GetMapping("/breeds")
    public String breeds(@RequestParam(defaultValue = "") String q, Model model) {
        try {
            List<Breed> all = service.getBreeds();
            List<Breed> matches = all.stream()
                    .filter(breed -> breed.getName() != null
                            && breed.getName().toLowerCase().contains(q.toLowerCase()))
                    .toList();
            model.addAttribute("breeds", matches);
        } catch (Exception e) {
            model.addAttribute("error", "Could not load breeds: " + e.getMessage());
        }
        model.addAttribute("q", q);
        return "breeds/list";
    }
}
