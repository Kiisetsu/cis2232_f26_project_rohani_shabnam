package ca.hccis.adoption.client;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Scanner;

/**
 * Console client for testing the animal REST services. Start the Spring Boot app first,
 * then run this class's {@code main}. Getting all, adding and deleting need a token, so choose
 * "Get a token" before those options.
 *
 * @author Shabnam Rohani
 */
public class AnimalApiClient {

    private static final String BASE_URL = "http://localhost:8080";
    private static final Gson PRETTY = new GsonBuilder().setPrettyPrinting().create();

    private final HttpClient http = HttpClient.newHttpClient();
    private String token = "";

    /**
     * Starts the client.
     *
     * @param args not used
     */
    public static void main(String[] args) {
        new AnimalApiClient().run();
    }

    /**
     * Shows the menu until the user exits.
     */
    private void run() {
        Scanner in = new Scanner(System.in);
        String choice = "";
        while (!"0".equals(choice)) {
            System.out.println();
            System.out.println("1) Get all animals (needs token)");
            System.out.println("2) Get one animal");
            System.out.println("3) Add an animal (needs token)");
            System.out.println("4) Delete an animal (needs token)");
            System.out.println("5) Get a token");
            System.out.println("6) Clear the token (to test a 401)");
            System.out.println("0) Exit");
            System.out.print("Option: ");
            choice = in.nextLine().trim();
            try {
                handle(choice, in);
            } catch (IOException e) {
                System.out.println("Could not reach the server: " + e.getMessage());
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }
        }
    }

    /**
     * Runs one menu option.
     *
     * @param choice the option typed by the user
     * @param in     the keyboard
     * @throws IOException          if the server cannot be reached
     * @throws InterruptedException if the request is interrupted
     */
    private void handle(String choice, Scanner in) throws IOException, InterruptedException {
        switch (choice) {
            case "1" -> show(send("GET", "/api/animals", null));
            case "2" -> show(send("GET", "/api/animals/" + ask(in, "Id: "), null));
            case "3" -> {
                JsonObject animal = new JsonObject();
                animal.addProperty("name", ask(in, "Name: "));
                animal.addProperty("sex", ask(in, "Sex (Male/Female): "));
                animal.addProperty("species", ask(in, "Species (cat/dog): "));
                animal.addProperty("colour", ask(in, "Colour: "));
                animal.addProperty("coat", ask(in, "Coat (Short/Medium/Long/Bald): "));
                try {
                    animal.addProperty("age", Double.parseDouble(ask(in, "Age: ")));
                } catch (NumberFormatException e) {
                    System.out.println("Age must be a number.");
                    return;
                }
                show(send("POST", "/api/animals", animal.toString()));
            }
            case "4" -> show(send("DELETE", "/api/animals/" + ask(in, "Id: "), null));
            case "5" -> getToken(in);
            case "6" -> {
                token = "";
                System.out.println("Token cleared.");
            }
            case "0" -> System.out.println("Goodbye.");
            default -> System.out.println("Please choose a number from the menu.");
        }
    }

    /**
     * Logs in and keeps the token for later requests.
     *
     * @param in the keyboard
     * @throws IOException          if the server cannot be reached
     * @throws InterruptedException if the request is interrupted
     */
    private void getToken(Scanner in) throws IOException, InterruptedException {
        JsonObject login = new JsonObject();
        login.addProperty("username", ask(in, "Username: "));
        login.addProperty("password", ask(in, "Password: "));
        HttpResponse<String> response = send("POST", "/api/auth/token", login.toString());
        if (response.statusCode() == 200) {
            token = JsonParser.parseString(response.body()).getAsJsonObject()
                    .get("access_token").getAsString();
            System.out.println("200 - token saved.");
        } else {
            show(response);
        }
    }

    /**
     * Sends a request to the server.
     *
     * @param method the HTTP method
     * @param path   the path, starting with /
     * @param body   the JSON body, or null for none
     * @return the response
     * @throws IOException          if the server cannot be reached
     * @throws InterruptedException if the request is interrupted
     */
    private HttpResponse<String> send(String method, String path, String body)
            throws IOException, InterruptedException {
        HttpRequest.Builder request = HttpRequest.newBuilder(URI.create(BASE_URL + path))
                .header("Accept", "application/json");
        if (!token.isEmpty()) {
            request.header("Authorization", "Bearer " + token);
        }
        if (body == null) {
            request.method(method, HttpRequest.BodyPublishers.noBody());
        } else {
            request.header("Content-Type", "application/json");
            request.method(method, HttpRequest.BodyPublishers.ofString(body));
        }
        return http.send(request.build(), HttpResponse.BodyHandlers.ofString());
    }

    /**
     * Prints the status code and the JSON body.
     *
     * @param response the response to print
     */
    private void show(HttpResponse<String> response) {
        System.out.println("Status: " + response.statusCode());
        String body = response.body();
        if (body == null || body.isBlank()) {
            return;
        }
        try {
            JsonElement json = JsonParser.parseString(body);
            System.out.println(PRETTY.toJson(json));
        } catch (RuntimeException e) {
            System.out.println(body);
        }
    }

    /**
     * Asks the user for a value.
     *
     * @param in     the keyboard
     * @param prompt the question
     * @return what the user typed
     */
    private String ask(Scanner in, String prompt) {
        System.out.print(prompt);
        return in.nextLine().trim();
    }
}
