package tn.unishop.orchestrateur;

import org.camunda.bpm.spring.boot.starter.annotation.EnableProcessApplication;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@EnableProcessApplication
public class OrchestrateurApplication {
    public static void main(String[] args) {
        SpringApplication.run(OrchestrateurApplication.class, args);
    }
}
