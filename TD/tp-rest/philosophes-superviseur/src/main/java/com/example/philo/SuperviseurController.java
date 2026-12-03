package com.example.philo;

import java.util.ArrayList;
import java.util.List;

import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;


@RestController
@Profile("superviseur")
public class SuperviseurController {

    private static final int N = 5;

    private final boolean[] fourchetteUtilisee = new boolean[N];
    private final List<Integer> ordreService = new ArrayList<>();
    private int termines = 0;

    @PostMapping("/fourchettes/prendre")
    public synchronized ResponseEntity<String> prendre(@RequestParam int philo) {
        int g = philo;
        int d = (philo + 1) % N;
        if (fourchetteUtilisee[g] || fourchetteUtilisee[d]) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body("OCCUPEES");
        }
        fourchetteUtilisee[g] = true;
        fourchetteUtilisee[d] = true;
        ordreService.add(philo);
        System.out.println("Superviseur : fourchettes données au philosophe " + philo);
        return ResponseEntity.ok("OK");
    }

    @PostMapping("/fourchettes/rendre")
    public synchronized ResponseEntity<String> rendre(@RequestParam int philo) {
        fourchetteUtilisee[philo] = false;
        fourchetteUtilisee[(philo + 1) % N] = false;
        return ResponseEntity.ok("OK");
    }

    @PostMapping("/fin")
    public synchronized ResponseEntity<String> fin(@RequestParam int philo) {
        termines++;
        System.out.println("Superviseur : philosophe " + philo + " a terminé (" + termines + "/" + N + ")");
        if (termines == N) {
            System.out.println("=== Ordre dans lequel les philosophes ont été servis : " + ordreService + " ===");
        }
        return ResponseEntity.ok("OK");
    }
}
