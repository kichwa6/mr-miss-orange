package com.orange.voting;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class VotingApplication {
    public static void main(String[] args) {
        // This tells Java it's okay to draw images without a screen
        System.setProperty("java.awt.headless", "true"); 
        SpringApplication.run(VotingApplication.class, args);
    }
}