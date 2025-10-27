package com.example.schoolcrm.config;


import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SwaggerConfig {
    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("School CRM API")
                        .description("API для работы с системой языковой школы")
                        .version("v1.0")
                        .contact(new Contact()
                                .name("School Support")
                                .email("support@school.com")));
    }
}
