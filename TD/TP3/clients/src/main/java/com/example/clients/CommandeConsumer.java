package com.example.clients;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class CommandeConsumer {

    private final Map<Long, Integer> compteurs = new ConcurrentHashMap<>();

    @KafkaListener(topics = "commandes-creees", groupId = "clients-group")
    public void recevoir(CommandeEvent event) {
        int total = compteurs.merge(event.getClientId(), 1, Integer::sum);
        System.out.println("Client " + event.getClientId()
            + " | produit : " + event.getProduit()
            + " | montant : " + event.getMontant()
            + " | total commandes du client : " + total);
    }
}