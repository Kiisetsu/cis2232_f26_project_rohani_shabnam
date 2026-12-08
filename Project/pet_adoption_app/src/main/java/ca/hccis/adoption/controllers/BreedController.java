package ca.hccis.adoption.controllers;

import ca.hccis.adoption.entity.Breed;
import ca.hccis.adoption.API.BreedApiService;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;


@org.springframework.stereotype.Controller
public class BreedController {

    private final BreedApiService service;

    public BreedController(BreedApiService service) { this.service = service; }

    @GetMapping("/breeds")
    public String breeds(@RequestParam(defaultValue = "") String q, Model model) {
        try {
            List<Breed> all = service.getBreeds();
            List<Breed> matches = all.stream()
                    .filter(b -> b.getName() != null
                            && b.getName().toLowerCase().contains(q.toLowerCase()))
                    .toList();
            model.addAttribute("breeds", matches);
        } catch (Exception e) {
            model.addAttribute("error", "Could not load breeds: " + e.getMessage());
        }
        model.addAttribute("q", q);
        return "breeds/list";
    }
}
