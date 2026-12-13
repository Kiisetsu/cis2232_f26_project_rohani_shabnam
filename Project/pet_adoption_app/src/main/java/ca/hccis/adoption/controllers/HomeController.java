package ca.hccis.adoption.controllers;

import ca.hccis.adoption.dao.AnimalDAO;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.sql.SQLException;
import java.util.Map;

/**
 * Shows the home page, which has a chart of the number of animals for each species.
 *
 * @author Shabnam Rohani
 */
@org.springframework.stereotype.Controller
public class HomeController {

    private final AnimalDAO dao;

    /**
     * Creates the controller.
     *
     * @param dao the DAO used to count the animals
     */
    public HomeController(AnimalDAO dao) {
        this.dao = dao;
    }

    /**
     * Shows the home page.
     *
     * @param model the model passed to the view
     * @return the name of the home view
     */
    @GetMapping("/")
    public String home(Model model) {
        try {
            Map<String, Integer> counts = dao.countBySpecies();
            model.addAttribute("speciesNames", counts.keySet());
            model.addAttribute("speciesCounts", counts.values());
        } catch (SQLException e) {
            model.addAttribute("error", "Could not load animals: " + e.getMessage());
        }
        return "index";
    }
}
