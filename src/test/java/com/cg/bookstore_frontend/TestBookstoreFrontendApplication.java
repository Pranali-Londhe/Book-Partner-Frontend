package com.cg.bookstore_frontend;

import org.springframework.boot.SpringApplication;

public class TestBookstoreFrontendApplication {

	public static void main(String[] args) {
		SpringApplication.from(BookstoreFrontendApplication::main).with(TestcontainersConfiguration.class).run(args);
	}

}
