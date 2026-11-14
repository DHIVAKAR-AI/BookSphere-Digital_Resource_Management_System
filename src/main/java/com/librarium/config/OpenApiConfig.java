package com.librarium.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI librariumOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Librarium — Library Management System API")
                        .description("RESTful API documentation for Librarium full-stack library management system")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("Librarium Admin")
                                .email("admin@librarium.local"))
                        .license(new License()
                                .name("Apache 2.0")
                                .url("https://www.apache.org/licenses/LICENSE-2.0")));
    }
}

