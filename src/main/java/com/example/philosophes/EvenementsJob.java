package com.example.philosophes;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
public class EvenementsJob {

    private final KafkaTemplate<String, String> kafka;

    public EvenementsJob(KafkaTemplate<String, String> kafka) {
        this.kafka = kafka;
    }

    public void publier(String jobId, int nbNoeuds) {
        kafka.send("jobs-termines", jobId, "Job " + jobId + " termine, " + nbNoeuds + " noeuds");
    }

    @KafkaListener(topics = "jobs-termines")
    public void recevoir(String message) {
        System.out.println("[KAFKA] " + message);
    }
}