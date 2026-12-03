package com.example.philo.distribue;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/fork")
public class ForkController {

    private final Philosophe philosophe;

    public ForkController(Philosophe philosophe) {
        this.philosophe = philosophe;
    }

    @PostMapping("/request")
    public ResponseEntity<Boolean> request(@RequestParam int from) {
        return ResponseEntity.ok(philosophe.onRequest(from));
    }

    @PostMapping("/give")
    public ResponseEntity<Void> give(@RequestParam int from) {
        philosophe.onGive(from);
        return ResponseEntity.ok().build();
    }
}
