package com.cg.bookstore_frontend;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(scanBasePackages = "com.cg")
public class BookstoreFrontendApplication {

	public static void main(String[] args) {
		SpringApplication.run(
				BookstoreFrontendApplication.class, args
		);
	}
}