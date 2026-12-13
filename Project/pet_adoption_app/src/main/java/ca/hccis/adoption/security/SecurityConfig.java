package ca.hccis.adoption.security;

import com.nimbusds.jose.jwk.source.ImmutableSecret;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.security.web.SecurityFilterChain;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;

/**
 * Security settings.
 * <p>
 * Getting all animals ({@code GET /api/animals}) and adding or deleting animals ({@code POST /api/animals} and
 * {@code DELETE /api/animals/**}) needs a valid JWT in an {@code Authorization: Bearer}
 * header. Everything else (web pages, get one, Swagger, GraphQL) stays open.
 * A missing or invalid token gets a 401 response.
 * <p>
 * Tokens are signed with a shared secret (HS256) taken from {@code app.jwt.secret}.
 *
 * @author Shabnam Rohani
 */
@Configuration
public class SecurityConfig {

    /**
     * Builds the security filter chain.
     *
     * @param http the security builder provided by Spring
     * @return the filter chain
     * @throws Exception if the chain cannot be built
     */
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(HttpMethod.GET, "/api/animals").authenticated()
                        .requestMatchers(HttpMethod.POST, "/api/animals").authenticated()
                        .requestMatchers(HttpMethod.DELETE, "/api/animals/**").authenticated()
                        .anyRequest().permitAll())
                .oauth2ResourceServer(oauth -> oauth.jwt(Customizer.withDefaults()))
                .csrf(csrf -> csrf.disable());
        return http.build();
    }

    /**
     * Creates the signing key from the configured secret.
     *
     * @param secret the shared secret (at least 32 characters)
     * @return the HMAC key
     */
    @Bean
    public SecretKey jwtSecretKey(@Value("${app.jwt.secret}") String secret) {
        return new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
    }

    /**
     * Checks the signature of incoming tokens.
     *
     * @param key the signing key
     * @return the decoder
     */
    @Bean
    public JwtDecoder jwtDecoder(SecretKey key) {
        return NimbusJwtDecoder.withSecretKey(key).macAlgorithm(MacAlgorithm.HS256).build();
    }

    /**
     * Creates (signs) new tokens.
     *
     * @param key the signing key
     * @return the encoder
     */
    @Bean
    public JwtEncoder jwtEncoder(SecretKey key) {
        return new NimbusJwtEncoder(new ImmutableSecret<>(key));
    }
}
