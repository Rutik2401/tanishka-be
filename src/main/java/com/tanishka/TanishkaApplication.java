package com.tanishka;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

/**
 * Tanishka Garments — modular monolith entry point.
 *
 * <p>Modules live under sibling packages (identity, school, catalog, inventory,
 * orders, billing, pricing, reporting, notification, cms) with a shared kernel in
 * {@code com.tanishka.common}. Cross-module collaboration goes through service
 * interfaces and domain events, never through another module's entities/repos.
 */
@SpringBootApplication
@EnableAsync
public class TanishkaApplication {

    public static void main(String[] args) {
        SpringApplication.run(TanishkaApplication.class, args);
    }
}
