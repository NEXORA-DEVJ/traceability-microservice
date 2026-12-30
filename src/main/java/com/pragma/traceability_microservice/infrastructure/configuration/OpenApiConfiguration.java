package com.pragma.traceability_microservice.infrastructure.configuration;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfiguration {

    private static final String API_TITLE = "Traceability microservice API";
    private static final String API_VERSION = "1.0.0";
    private static final String API_DESCRIPTION = "REST API for the status history of the food court orders";

    @Bean
    public OpenAPI traceabilityOpenApi(){

        return new OpenAPI().info(new Info()
                .title(API_TITLE)
                .version(API_VERSION)
                .description(API_DESCRIPTION));
    }
}