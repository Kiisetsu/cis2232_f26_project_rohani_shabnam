package ca.hccis.adoption.controllers;

import ca.hccis.adoption.dao.AnimalDAO;
import ca.hccis.adoption.dao.AnimalDAO.AnimalRow;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * The "animals by species and age" report.
 * <p>
 * The user chooses a species and an age range. The matching animals are shown in a table
 * and a chart, and are also saved to a text file in {@code c:\cis2232\}.
 *
 * @author Shabnam Rohani
 */
@Controller
public class ReportController {

    private final AnimalDAO dao;

    /**
     * Creates the controller.
     *
     * @param dao the DAO used to run the report query
     */
    public ReportController(AnimalDAO dao) {
        this.dao = dao;
    }

    /**
     * Shows the form where the report criteria are entered.
     *
     * @return the name of the input view
     */
    @GetMapping("/reports/animals")
    public String input() {
        return "reports/animalInput";
    }

    /**
     * Runs the report, saves it to a file and shows the results.
     *
     * @param species the species to report on
     * @param minAge  the youngest age to include
     * @param maxAge  the oldest age to include
     * @param model   the model passed to the view
     * @return the name of the results view
     */
    @PostMapping("/reports/animals")
    public String run(@RequestParam String species,
                      @RequestParam double minAge,
                      @RequestParam double maxAge,
                      Model model) {
        if (minAge > maxAge) {
            model.addAttribute("error", "The minimum age cannot be greater than the maximum age.");
            return "reports/animalResults";
        }
        try {
            List<AnimalRow> rows = dao.findBySpeciesAndAge(species, minAge, maxAge);
            String fileName = writeReportFile(species, minAge, maxAge, rows);

            model.addAttribute("rows", rows);
            model.addAttribute("names", rows.stream().map(AnimalRow::name).toList());
            model.addAttribute("ages", rows.stream().map(AnimalRow::age).toList());
            model.addAttribute("species", species);
            model.addAttribute("minAge", minAge);
            model.addAttribute("maxAge", maxAge);
            model.addAttribute("fileName", fileName);
        } catch (SQLException | IOException e) {
            model.addAttribute("error", "Report failed: " + e.getMessage());
        }
        return "reports/animalResults";
    }

    /**
     * Saves the report to a text file named AnimalsBySpeciesAndAge plus the date and time.
     *
     * @param species the species the report is for
     * @param minAge  the youngest age included
     * @param maxAge  the oldest age included
     * @param rows    the animals to write
     * @return the full name of the file that was written
     * @throws IOException if the folder or the file cannot be written
     */
    private String writeReportFile(String species, double minAge, double maxAge,
                                   List<AnimalRow> rows) throws IOException {
        Path folder = Paths.get("c:\\cis2232\\");
        Files.createDirectories(folder);

        String stamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmm"));
        Path file = folder.resolve("AnimalsBySpeciesAndAge" + stamp + ".txt");

        List<String> lines = new ArrayList<>();
        lines.add("Animals by species and age report");
        lines.add("Species: " + species + "   Age: " + minAge + " to " + maxAge);
        lines.add("");
        lines.add(String.format("%-5s %-15s %-8s %-8s %-12s %-8s %s",
                "ID", "Name", "Sex", "Species", "Colour", "Coat", "Age"));
        for (AnimalRow row : rows) {
            lines.add(String.format("%-5d %-15s %-8s %-8s %-12s %-8s %.1f",
                    row.id(), row.name(), row.sex(), row.species(), row.colour(), row.coat(), row.age()));
        }
        lines.add("");
        lines.add("Total animals: " + rows.size());

        Files.write(file, lines);
        return file.toString();
    }
}
