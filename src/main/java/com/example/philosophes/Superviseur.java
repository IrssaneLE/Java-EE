package com.example.philosophes;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;


@RestController
@Profile("superviseur")
public class Superviseur {

    private final Fourchettes fourchettes;

    public Superviseur(@Value("${superviseur.n:5}") int n,
                       @Value("${superviseur.verrou:false}") boolean verrou,
                       @Value("${superviseur.pause:0}") long pause) {
        this.fourchettes = new Fourchettes(n, verrou, pause);
    }

    @GetMapping("/fourchette/{id}")
    public boolean disponible(@PathVariable("id") int id) {
        return fourchettes.disponible(id);
    }

    @PostMapping("/fourchette/{id}/prendre")
    public ResponseEntity<String> prendre(@PathVariable("id") int id) {
        if (fourchettes.prendre(id)) {
            return ResponseEntity.ok("OK");
        }
        return ResponseEntity.status(HttpStatus.CONFLICT).body("DEJA PRISE");
    }

    @PostMapping("/fourchette/{id}/rendre")
    public String rendre(@PathVariable("id") int id) {
        fourchettes.rendre(id);
        return "OK";
    }

    @PostMapping("/fourchettes/prendre")
    public ResponseEntity<String> prendreDeux(@RequestParam("philosophe") int philosophe) {
        if (fourchettes.prendreDeux(philosophe)) {
            return ResponseEntity.ok("OK");
        }
        return ResponseEntity.status(HttpStatus.CONFLICT).body("REFUSE");
    }

    @PostMapping("/fourchettes/rendre")
    public String rendreDeux(@RequestParam("philosophe") int philosophe) {
        fourchettes.rendreDeux(philosophe);
        return "OK";
    }
}
