package ca.hccis.adoption.controllers;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.Map;

/**
 * Hands out JWTs for the demo. POST a username and password to {@code /api/auth/token}
 * and use the returned token as {@code Authorization: Bearer <token>} when adding or
 * deleting animals.
 * <p>
 * The login comes from {@code app.auth.username} and {@code app.auth.password}.
 *
 * @author Shabnam Rohani
 */
@RestController
@RequestMapping("/api/auth")
@Tag(name = "Authentication", description = "Get a JWT to use on the secured animal services")
public class AuthRestController {

    private final JwtEncoder encoder;
    private final String username;
    private final String password;
    private final long expirySeconds;

    /**
     * Creates the controller.
     *
     * @param encoder       signs the tokens
     * @param username      the accepted username
     * @param password      the accepted password
     * @param expirySeconds how long a token stays valid
     */
    public AuthRestController(JwtEncoder encoder,
                              @Value("${app.auth.username}") String username,
                              @Value("${app.auth.password}") String password,
                              @Value("${app.jwt.expiry-seconds}") long expirySeconds) {
        this.encoder = encoder;
        this.username = username;
        this.password = password;
        this.expirySeconds = expirySeconds;
    }

    /**
     * Login details sent to get a token.
     *
     * @param username the username
     * @param password the password
     */
    public record LoginRequest(String username, String password) {
    }

    /**
     * Creates a token when the login is correct.
     *
     * @param request the username and password
     * @return status 200 with the token, or status 401 if the login is wrong
     */
    @PostMapping("/token")
    @Operation(summary = "Get a JWT", description = "Send the username and password to get a bearer token.")
    public ResponseEntity<?> token(@RequestBody LoginRequest request) {
        if (request == null || !same(username, request.username()) || !same(password, request.password())) {
            return ResponseEntity.status(401).body(Map.of("error", "Invalid username or password."));
        }
        Instant now = Instant.now();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer("pet-adoption-app")
                .subject(username)
                .issuedAt(now)
                .expiresAt(now.plusSeconds(expirySeconds))
                .build();
        String jwt = encoder.encode(
                JwtEncoderParameters.from(JwsHeader.with(MacAlgorithm.HS256).build(), claims)).getTokenValue();
        return ResponseEntity.ok(Map.of(
                "access_token", jwt,
                "token_type", "Bearer",
                "expires_in", expirySeconds));
    }

    /**
     * Compares two texts without leaking where they differ.
     *
     * @param expected the correct value
     * @param given    the value that was sent
     * @return true if they match
     */
    private boolean same(String expected, String given) {
        if (given == null) {
            return false;
        }
        return MessageDigest.isEqual(expected.getBytes(StandardCharsets.UTF_8),
                given.getBytes(StandardCharsets.UTF_8));
    }
}
