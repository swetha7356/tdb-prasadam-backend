package com.tdb.prasadam.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI prasadamOpenApi() {
        return new OpenAPI().info(new Info()
                .title("TDB Prasadam Pre-order API")
                .version("0.0.1")
                .description("Pre-order prasadam items for collection at a temple counter"));
    }
}
