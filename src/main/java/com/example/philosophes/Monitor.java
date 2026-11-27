package com.example.philosophes;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;


@RestController
@Profile("monitor")
public class Monitor {

    @Value("${monitor.n:5}")
    private int n;

    @Value("${monitor.verifier-voisins:false}")
    private boolean verifierVoisins;

    private final List<Evenement> historique = new ArrayList<>();
    private final Map<Integer, String> etats = new TreeMap<>();
    private final List<String> anomalies = new ArrayList<>();

    @PostMapping("/evenements")
    public synchronized void recevoir(@RequestBody Evenement e) {
        historique.add(e);
        etats.put(e.philosophe(), e.type());
        System.out.println("P" + e.philosophe() + " " + e.type() + " (horloge " + e.horloge() + ")");

        if (verifierVoisins && e.type().equals("EATING")) {
            int gauche = (e.philosophe() + n - 1) % n;
            int droite = (e.philosophe() + 1) % n;
            if ("EATING".equals(etats.get(gauche)) || "EATING".equals(etats.get(droite))) {
                String message = "P" + e.philosophe() + " mange en même temps qu'un voisin";
                anomalies.add(message);
                System.out.println("ANOMALIE : " + message);
            }
        }
    }

    @GetMapping("/etat")
    public synchronized Map<Integer, String> etat() {
        return new TreeMap<>(etats);
    }

    @GetMapping("/historique")
    public synchronized List<Evenement> historique() {
        List<Evenement> copie = new ArrayList<>(historique);
        copie.sort(Comparator.comparingInt(Evenement::horloge).thenComparingInt(Evenement::philosophe));
        return copie;
    }

    @GetMapping("/anomalies")
    public synchronized List<String> anomalies() {
        return new ArrayList<>(anomalies);
    }
}
