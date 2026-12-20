package com.noter;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class NoterApiApplication {

    @Bean
    public NoteService noteService() throws java.io.IOException {
        return new NoteService();
    }

    public static void main(String[] args) {
        SpringApplication.run(NoterApiApplication.class, args);
    }
}
