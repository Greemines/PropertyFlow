package com.propertyflow.propertyflow.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI propertyFlowOpenApi() {
        return new OpenAPI().info(new Info()
                .title("PropertyFlow API")
                .version("1.0")
                .description("REST endpoints of the PropertyFlow real estate management platform: map points, visit booking, deal approval and notifications."));
    }
}