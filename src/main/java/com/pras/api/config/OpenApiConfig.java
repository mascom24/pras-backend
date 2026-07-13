package com.pras.api.config;

import io.swagger.v3.oas.models.ExternalDocumentation;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI prasOpenAPI() {

        return new OpenAPI()

                .info(new Info()

                        .title("PRAS API")

                        .description("Password Recovery API Service")

                        .version("1.0.0")

                        .contact(new Contact()

                                .name("PRAS")

                                .email("support@pras.local"))

                        .license(new License()

                                .name("MIT License")))

                .externalDocs(new ExternalDocumentation()

                        .description("PRAS Documentation"));
    }

}