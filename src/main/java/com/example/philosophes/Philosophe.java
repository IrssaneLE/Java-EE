package com.example.philosophes;

import java.util.Random;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;


@Component
@Profile("philosophe")
public class Philosophe implements CommandLineRunner {

    @Value("${philosophe.id}")
    private int id;

    @Value("${philosophe.n:5}")
    private int n;

    @Value("${philosophe.mode:libre}")
    private String mode;

    @Value("${philosophe.pause:0}")
    private long pause;

    @Value("${superviseur.url:http://localhost:8090}")
    private String urlSuperviseur;

    @Value("${monitor.url:http://localhost:8080}")
    private String urlMonitor;

    private final RestTemplate http = new RestTemplate();
    private final Random alea = new Random();
    private int horloge = 0; // horloge logique locale

    @Override
    public void run(String... args) {
        new Thread(this::vivre).start();
    }

    private void vivre() {
        int gauche = id;
        int droite = (id + 1) % n;

        while (true) {
            dormirAlea(500, 2000);

            envoyer("HUNGRY");

            if (mode.equals("une_par_une")) {
                prendreUne(gauche);
                dormir(pause);
                prendreUne(droite);
            } else if (mode.equals("deux")) {
                while (!poster(urlSuperviseur + "/fourchettes/prendre?philosophe=" + id)) {
                    dormir(100);
                }
            }

            envoyer("EATING");
            dormirAlea(500, 1500);

            envoyer("DONE");

            if (mode.equals("une_par_une")) {
                poster(urlSuperviseur + "/fourchette/" + gauche + "/rendre");
                poster(urlSuperviseur + "/fourchette/" + droite + "/rendre");
            } else if (mode.equals("deux")) {
                poster(urlSuperviseur + "/fourchettes/rendre?philosophe=" + id);
            }
        }
    }


    private void prendreUne(int fourchette) {
        while (true) {
            if (disponible(fourchette) && poster(urlSuperviseur + "/fourchette/" + fourchette + "/prendre")) {
                return;
            }
            dormir(100);
        }
    }

    private boolean disponible(int fourchette) {
        try {
            Boolean libre = http.getForObject(urlSuperviseur + "/fourchette/" + fourchette, Boolean.class);
            return libre != null && libre;
        } catch (RestClientException e) {
            return false;
        }
    }


    private boolean poster(String url) {
        try {
            http.postForObject(url, null, String.class);
            return true;
        } catch (RestClientException e) {
            return false;
        }
    }

    private void envoyer(String type) {
        horloge++;
        try {
            http.postForObject(urlMonitor + "/evenements", new Evenement(id, type, horloge), Void.class);
        } catch (RestClientException e) {
            System.out.println("Moniteur injoignable, événement perdu : " + type);
        }
        System.out.println("Philosophe " + id + " : " + type);
    }

    private void dormirAlea(int min, int max) {
        dormir(min + alea.nextInt(max - min + 1));
    }

    private void dormir(long ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
