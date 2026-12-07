// Defines the frontend configuration package
package com.cg.frontend.config;

// Imports the annotation for reading properties
import org.springframework.beans.factory.annotation.Value;

// Imports the annotation for creating beans
import org.springframework.context.annotation.Bean;

// Imports the configuration annotation
import org.springframework.context.annotation.Configuration;

// Imports RestClient for backend communication
import org.springframework.web.client.RestClient;

// Registers the configuration class
@Configuration
public class RestClientConfig {

    // Creates a reusable RestClient bean
    @Bean
    public RestClient restClient(
            @Value("${backend.base-url}") String backendBaseUrl) {

        // Configures the backend API URL
        return RestClient.builder()
                .baseUrl(backendBaseUrl)
                .build();

    } // End of method

} // End of class