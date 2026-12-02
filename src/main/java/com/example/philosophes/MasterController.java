package com.example.philosophes;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class MasterController {

    private final MasterClient master;
    private final EvenementsJob evenements;

    public MasterController(
            @Value("${workers.urls:http://localhost:8081,http://localhost:8082}") List<String> workers,
            EvenementsJob evenements) {
        this.master = new MasterClient(workers);
        this.evenements = evenements;
    }

    @PostMapping("/degres")
    public Map<Integer, Integer> degres(@RequestBody GrapheRequete requete) throws Exception {
        String jobId = UUID.randomUUID().toString();
        Map<Integer, Integer> resultat = master.calculerDegres(jobId, requete.noeuds(), requete.aretes());
        evenements.publier(jobId, requete.noeuds().size());
        return resultat;
    }
}