package com.example.philo.distribue;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class Philosophe implements ApplicationRunner {

    private static final int N = 5;

    private final int id;
    private final int basePort;
    private final RestClient rest = RestClient.create();

    private final Object lock = new Object();
    private final boolean[] has = new boolean[2];
    private final boolean[] dirty = {true, true};
    private final boolean[] deferred = new boolean[2];
    private final boolean[] requested = new boolean[2];
    private boolean mange = false;

    public Philosophe(@Value("${philosophe.id}") int id,
                      @Value("${philosophe.base-port:8100}") int basePort) {
        this.id = id;
        this.basePort = basePort;
        has[0] = (id == 0);
        has[1] = (id != N - 1);
    }

    private int voisin(int cote) {
        return cote == 0 ? (id + N - 1) % N : (id + 1) % N;
    }

    private String url(int cote) {
        return "http://localhost:" + (basePort + voisin(cote));
    }

    private int coteDe(int from) {
        return from == voisin(0) ? 0 : 1;
    }


    public boolean onRequest(int from) {
        int c = coteDe(from);
        synchronized (lock) {
            if (has[c] && dirty[c] && !mange) {
                has[c] = false;
                requested[c] = false;
                lock.notifyAll();
                return true;
            }
            if (has[c]) {
                deferred[c] = true;
            }
            return false;
        }
    }

    public void onGive(int from) {
        int c = coteDe(from);
        synchronized (lock) {
            has[c] = true;
            dirty[c] = false;
            requested[c] = false;
            lock.notifyAll();
        }
    }


    @Override
    public void run(ApplicationArguments args) {
        new Thread(this::vivre, "philosophe-" + id).start();
    }

    private void vivre() {
        try {
            etat("réfléchir");
            dormir(500, 1500);

            etat("attendre");
            obtenirFourchettes();

            etat("manger");
            dormir(500, 1000);

            List<Integer> aEnvoyer = new ArrayList<>();
            synchronized (lock) {
                mange = false;
                dirty[0] = dirty[1] = true;
                for (int c = 0; c < 2; c++) {
                    if (deferred[c]) {
                        deferred[c] = false;
                        has[c] = false;
                        aEnvoyer.add(c);
                    }
                }
            }
            for (int c : aEnvoyer) {
                envoyerFourchette(c);
            }
            etat("fin");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private void obtenirFourchettes() throws InterruptedException {
        while (true) {
            List<Integer> aDemander = new ArrayList<>();
            synchronized (lock) {
                if (has[0] && has[1]) {
                    mange = true;
                    return;
                }
                for (int c = 0; c < 2; c++) {
                    if (!has[c] && !requested[c]) {
                        requested[c] = true;
                        aDemander.add(c);
                    }
                }
            }
            for (int c : aDemander) {
                demander(c);
            }
            synchronized (lock) {
                if (!(has[0] && has[1])) {
                    lock.wait(300);
                }
            }
        }
    }

    private void demander(int c) throws InterruptedException {
        try {
            Boolean ok = rest.post()
                    .uri(url(c) + "/fork/request?from={id}", id)
                    .retrieve().body(Boolean.class);
            if (Boolean.TRUE.equals(ok)) {
                onGive(voisin(c));
            }
        } catch (Exception e) {
            // voisin pas encore démarré : on réessaiera
            synchronized (lock) {
                requested[c] = false;
            }
            Thread.sleep(300);
        }
    }

    private void envoyerFourchette(int c) throws InterruptedException {
        for (int essai = 0; essai < 50; essai++) {
            try {
                rest.post().uri(url(c) + "/fork/give?from={id}", id)
                        .retrieve().toBodilessEntity();
                return;
            } catch (Exception e) {
                Thread.sleep(200);
            }
        }
    }

    private void etat(String e) {
        System.out.println("Philosophe " + id + " : " + e);
    }

    private static void dormir(int min, int max) throws InterruptedException {
        Thread.sleep(ThreadLocalRandom.current().nextInt(min, max));
    }
}
