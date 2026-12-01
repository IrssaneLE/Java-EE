package com.example.philosophes;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

public class MasterClient {

    private final HttpClient http = HttpClient.newHttpClient();
    private final ObjectMapper mapper = new ObjectMapper();
    private final List<String> workers;

    public MasterClient(List<String> workers) {
        this.workers = workers;
    }

    public Map<Integer, Integer> calculerDegres(String jobId, List<Integer> noeuds,
            List<Arete> aretes) throws Exception {
		List<Tache> taches = Master.decouper(jobId, noeuds, aretes, workers.size());
		
		List<CompletableFuture<Resultat>> envois = new ArrayList<>();
		for (Tache t : taches) {
			envois.add(envoyerAvecReprise(t, 0));
		}
		
		Map<Integer, Integer> fusion = new HashMap<>();
		for (CompletableFuture<Resultat> f : envois) {
			fusion.putAll(f.get().degres());
		}
		return fusion;
	}
		
	//essai = nombre de Workers déjà tentés pour cette tâche
	private CompletableFuture<Resultat> envoyerAvecReprise(Tache t, int essai) {
		if (essai >= workers.size()) {
			return CompletableFuture.failedFuture(
			new RuntimeException("Tous les Workers ont échoué pour la tâche " + t.taskId()));
		}
		
		String urlWorker = workers.get((t.taskId() + essai) % workers.size());
		try {
			return envoyer(urlWorker, t)
			.handle((resultat, erreur) -> {
				if (erreur == null) {
					return CompletableFuture.completedFuture(resultat);
				}
				System.out.println("Echec " + urlWorker + " pour la tâche "
				+ t.taskId() + ", reprise sur un autre Worker");
				return envoyerAvecReprise(t, essai + 1);
			})
			.thenCompose(f -> f);
		} catch (Exception e) {
				return envoyerAvecReprise(t, essai + 1);
		}
	}

    private CompletableFuture<Resultat> envoyer(String urlWorker, Tache t) throws Exception {
        String json = mapper.writeValueAsString(t);
        HttpRequest req = HttpRequest.newBuilder()
            .uri(URI.create(urlWorker + "/calculer"))
            .header("Content-Type", "application/json")
            .timeout(Duration.ofSeconds(5))
            .POST(HttpRequest.BodyPublishers.ofString(json))
            .build();

        return http.sendAsync(req, HttpResponse.BodyHandlers.ofString())
            .thenApply(rep -> {
                try {
                    return mapper.readValue(rep.body(), Resultat.class);
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            });
    }
}