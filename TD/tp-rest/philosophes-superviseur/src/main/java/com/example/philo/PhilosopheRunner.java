package com.example.philo;

import java.util.concurrent.ThreadLocalRandom;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

@Component
@Profile("philosophe")
public class PhilosopheRunner implements ApplicationRunner {

    private final int id;
    private final RestClient superviseur;

    public PhilosopheRunner(@Value("${philosophe.id}") int id,
                            @Value("${superviseur.url}") String url) {
        this.id = id;
        this.superviseur = RestClient.create(url);
    }

    @Override
    public void run(ApplicationArguments args) {
        Thread t = new Thread(this::vivre, "philosophe-" + id);
        t.start();
    }

    private void vivre() {
        try {
            etat("réfléchir");
            dormir(500, 1500);

            etat("attendre");
            while (!prendreFourchettes()) {
                dormir(100, 300);
            }

            etat("manger");
            dormir(500, 1000);

            superviseur.post().uri("/fourchettes/rendre?philo={id}", id).retrieve().toBodilessEntity();
            superviseur.post().uri("/fin?philo={id}", id).retrieve().toBodilessEntity();
            etat("fin");
            System.exit(0);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private boolean prendreFourchettes() {
        try {
            superviseur.post().uri("/fourchettes/prendre?philo={id}", id).retrieve().toBodilessEntity();
            return true;
        } catch (HttpClientErrorException e) {
            if (e.getStatusCode() == HttpStatus.CONFLICT) {
                return false;
            }
            throw e;
        }
    }

    private void etat(String e) {
        System.out.println("Philosophe " + id + " : " + e);
    }

    private static void dormir(int min, int max) throws InterruptedException {
        Thread.sleep(ThreadLocalRandom.current().nextInt(min, max));
    }
}
