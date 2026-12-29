
package com.peerlearn.profile.config;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI profileOpenAPI() {

        return new OpenAPI()
                .components(new Components()
                        .addSecuritySchemes("bearerAuth",
                                new SecurityScheme()
                                        .type(SecurityScheme.Type.HTTP)
                                        .scheme("bearer")
                                        .bearerFormat("JWT")
                                        .description("JWT obtenu depuis MS1"))

                        .addSecuritySchemes("userId",
                                new SecurityScheme()
                                        .type(SecurityScheme.Type.APIKEY)
                                        .in(SecurityScheme.In.HEADER)
                                        .name("X-User-Id"))

                        .addSecuritySchemes("userRole",
                                new SecurityScheme()
                                        .type(SecurityScheme.Type.APIKEY)
                                        .in(SecurityScheme.In.HEADER)
                                        .name("X-User-Role"))
                )
                
                .addSecurityItem(new SecurityRequirement()
        .addList("userId")
        .addList("userRole"))
        .info(new Info()
                        .title("PeerLearn - MS2 Profile")
                        .version("1.0.0")
                        .description("Profils etudiants : matieres, disponibilites "
                                + "et reputation des tuteurs."));
    }
}

