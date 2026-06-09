package com.tastenote;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class TasteNoteApplication {
    public static void main(String[] args) {
        SpringApplication.run(TasteNoteApplication.class, args);
    }
}
