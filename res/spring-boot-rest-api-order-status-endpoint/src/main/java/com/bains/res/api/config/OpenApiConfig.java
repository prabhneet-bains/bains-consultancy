package com.bains.res.api.config;

import io.swagger.v3.oas.models.ExternalDocumentation;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.OpenAPI;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Order Status API")
                        .version("v1")
                        .description("Read‑only endpoint to retrieve order status")
                        .contact(new Contact()
                                .name("Bains Consultancy")
                                .email("support@bains-consultancy.com")))
                .externalDocs(new ExternalDocumentation()
                        .description("Project Wiki")
                        .url("https://bains-consultancy.atlassian.net/wiki"));
    }
}
