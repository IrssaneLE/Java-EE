package com.example.demo.commande;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import io.github.resilience4j.timelimiter.annotation.TimeLimiter;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/commandes")
public class CommandeController {

    private final RestTemplate restTemplate;

    public CommandeController(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    @Retry(name = "clientService")
    @CircuitBreaker(name = "clientService", fallbackMethod = "clientFallback")
    @TimeLimiter(name= "clientService")
    @GetMapping("/{id}")
    public CompletableFuture<String> getCommande(@PathVariable Long id) {
        return CompletableFuture.supplyAsync(() -> {
            Client client = restTemplate.getForObject("http://localhost:8081/clients/1", Client.class);
            return "Commande " + id + " pour le client " + client.nom();
        });
    }


    public CompletableFuture<String> clientFallback(Long id, Throwable exception) {
        return CompletableFuture.completedFuture(
                "Service Client indisponible. Commande " + id + " traitée en mode dégradé"
        );
    }


}