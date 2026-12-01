package com.example.philosophes;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class WorkerController {

    @PostMapping("/calculer")
    public Resultat calculer(@RequestBody Tache tache) {
        return new Resultat(
            tache.jobId(),
            tache.taskId(),
            Worker.calculerDegres(tache)
        );
    }
}