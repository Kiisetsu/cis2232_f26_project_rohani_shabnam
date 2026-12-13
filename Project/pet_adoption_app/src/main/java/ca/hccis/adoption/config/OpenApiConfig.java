package ca.hccis.adoption.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.Components;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Swagger / OpenAPI settings. The UI is at {@code /swagger-ui.html}.
 * Adds a "bearerAuth" scheme so a JWT can be entered with the Authorize button.
 *
 * @author Shabnam Rohani
 */
@Configuration
public class OpenApiConfig {

    /**
     * Describes the API.
     *
     * @return the OpenAPI description
     */
    @Bean
    public OpenAPI petAdoptionOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("Pet Adoption API")
                        .version("1.0")
                        .description("Animals available for adoption. Adding and deleting need a JWT."))
                .components(new Components().addSecuritySchemes("bearerAuth",
                        new SecurityScheme()
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")));
    }
}
