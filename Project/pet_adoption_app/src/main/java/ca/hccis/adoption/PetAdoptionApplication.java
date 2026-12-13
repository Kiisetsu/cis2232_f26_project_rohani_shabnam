package ca.hccis.adoption;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Starts the Pet Adoption web application on the port set in {@code application.properties}.
 *
 * @author Shabnam Rohani
 */
@SpringBootApplication
public class PetAdoptionApplication {

    /**
     * Runs the application.
     *
     * @param args the command line arguments
     */
    public static void main(String[] args) {
        SpringApplication.run(PetAdoptionApplication.class, args);
    }
}
