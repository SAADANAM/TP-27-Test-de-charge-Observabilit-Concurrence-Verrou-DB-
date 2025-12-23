package com.example.bookservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Main entry point for the Book Service application.
 * This class initializes the Spring Boot context.
 */
@SpringBootApplication
public class BookServiceApplication {

    public static void main(String[] arguments) {
        SpringApplication.run(BookServiceApplication.class, arguments);
    }

}
