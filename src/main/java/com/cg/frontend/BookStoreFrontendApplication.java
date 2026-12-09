package com.cg.frontend;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(scanBasePackages = "com.cg")
public class BookStoreFrontendApplication {
    public static void main(String[] args) {
        SpringApplication.run(BookStoreFrontendApplication.class, args);
    }
}
