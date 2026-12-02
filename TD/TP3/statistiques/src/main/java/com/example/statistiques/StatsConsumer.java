package com.example.statistiques;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class StatsConsumer {

    private final Map<String, Integer> commandesParProduit = new ConcurrentHashMap<>();
    private final Map<String, Double> caParMois = new ConcurrentHashMap<>();

    @KafkaListener(topics = "commandes-creees", groupId = "statistiques-group")
    public void recevoir(CommandeEvent event) {
        if (event.getProduit() == null || event.getDate() == null) {
            System.out.println("Message invalide ignoré");
            return;
        }
        String mois = event.getDate().toString().substring(0, 7); // "2026-11"

        int nb = commandesParProduit.merge(event.getProduit(), 1, Integer::sum);
        double ca = caParMois.merge(mois, event.getMontant(), Double::sum);

        System.out.println("Produit " + event.getProduit() + " : " + nb + " commande(s)");
        System.out.println("CA du mois " + mois + " : " + ca);
    }

    public Map<String, Integer> getCommandesParProduit() { return commandesParProduit; }
    public Map<String, Double> getCaParMois() { return caParMois; }
}