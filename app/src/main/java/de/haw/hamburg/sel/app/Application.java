package de.haw.hamburg.sel.app;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Starting point of the application. Running {@code main} starts Spring, which finds
 * all controllers, services and repositories in this package and its sub-packages.
 */
@SpringBootApplication
public class Application {

	public static void main(String[] args) {
		SpringApplication.run(Application.class, args);
	}

}
