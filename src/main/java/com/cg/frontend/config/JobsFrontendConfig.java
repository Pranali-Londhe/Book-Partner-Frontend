package com.cg.frontend.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;

@Configuration
public class JobsFrontendConfig {

    @Bean("jobsRestTemplate")
    public RestTemplate jobsRestTemplate() {
        return new RestTemplate();
    }
}