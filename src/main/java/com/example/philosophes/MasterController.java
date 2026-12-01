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

    public MasterController(@Value("${master.workers:http://localhost:8081,http://localhost:8082}")
                            List<String> workers) {
        this.master = new MasterClient(workers);
    }

    @PostMapping("/degres")
    public Map<Integer, Integer> degres(@RequestBody GrapheRequete requete) throws Exception {
        String jobId = UUID.randomUUID().toString();
        return master.calculerDegres(jobId, requete.noeuds(), requete.aretes());
    }
}