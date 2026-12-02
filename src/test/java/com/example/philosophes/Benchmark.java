package com.example.philosophes;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.net.URI;
import java.net.http.*;
import java.util.*;

public class Benchmark {

    public static void main(String[] args) throws Exception {
        String url = args.length > 0 ? args[0] : "http://localhost:8080/degres";
        int[] tailles = {1000, 10000, 100000};
        int repetitions = 5;

        HttpClient client = HttpClient.newHttpClient();
        ObjectMapper mapper = new ObjectMapper();

        System.out.println("noeuds;aretes;temps_moyen_ms");
        for (int n : tailles) {
            Map<String, Object> g = GenerateurGraphe.generer(n, 5, 42L);
            String json = mapper.writeValueAsString(g);
            HttpRequest req = HttpRequest.newBuilder(URI.create(url))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(json))
                    .build();

            // Tour de chauffe ignoré
            client.send(req, HttpResponse.BodyHandlers.ofString());

            long total = 0;
            for (int r = 0; r < repetitions; r++) {
                long debut = System.nanoTime();
                HttpResponse<String> rep = client.send(req, HttpResponse.BodyHandlers.ofString());
                total += (System.nanoTime() - debut) / 1_000_000;
                if (rep.statusCode() != 200) {
                    System.err.println("Erreur HTTP " + rep.statusCode());
                }
            }
            int nbAretes = ((List<?>) g.get("aretes")).size();
            System.out.println(n + ";" + nbAretes + ";" + (total / repetitions));
        }
    }
}