package com.example.philosophes;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.beans.factory.annotation.Value;

@RestController
public class WorkerController {

    @Value("${worker.delai-ms:0}")
    private long delaiMs;

    @PostMapping("/calculer")
    public Resultat calculer(@RequestBody Tache tache) {
        if (delaiMs > 0) {
            try {
                Thread.sleep(delaiMs);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
        return new Resultat(
            tache.jobId(),
            tache.taskId(),
            Worker.calculerDegres(tache)
        );
    }
}