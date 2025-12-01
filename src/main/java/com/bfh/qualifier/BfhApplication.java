package com.bfh.qualifier;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import com.bfh.qualifier.service.StartupService;

@SpringBootApplication
public class BfhApplication {

    public static void main(String[] args) {
        SpringApplication.run(BfhApplication.class, args);
    }
    @Bean
    CommandLineRunner run(StartupService startupService) {
        return args -> {
            startupService.executeFlow();
        };
    }
}
