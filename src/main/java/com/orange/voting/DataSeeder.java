package com.orange.voting;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataSeeder implements CommandLineRunner {
    private final ContestantRepository contestants;
    public DataSeeder(ContestantRepository c) { this.contestants = c; }
    
    @Override
    public void run(String... args) {
        if (contestants.count() > 0) return;
        for (int i = 1; i <= 20; i++) {
            Contestant c = new Contestant(); 
            c.setSlot(i); 
            contestants.save(c);
        }
    }
}