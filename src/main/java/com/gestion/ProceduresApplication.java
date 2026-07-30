package com.gestion;

import com.gestion.vue.MainApp;
import javafx.application.Application;  // ← IMPORT JAVAFX
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class ProceduresApplication {

    public static void main(String[] args) {
        // Lancer Spring Boot
        SpringApplication.run(ProceduresApplication.class, args);
        System.out.println("✅ API REST démarrée sur http://localhost:8080");

        // Lancer JavaFX - Utiliser javafx.application.Application
        Application.launch(MainApp.class, args);  // ← Appel correct
    }
}