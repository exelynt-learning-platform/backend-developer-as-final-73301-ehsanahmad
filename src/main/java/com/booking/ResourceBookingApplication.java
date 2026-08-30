package com.booking;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import com.booking.service.SeedService;


@SpringBootApplication
public class ResourceBookingApplication {
    public static void main(String[] args) {
        SpringApplication.run(ResourceBookingApplication.class, args);
    }

    @Bean
    CommandLineRunner seedData(SeedService seedService) {
        return args -> seedService.seed();
    }
}
