package com.example.client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;

@RestController
@RequestMapping("/client")
public class ClientController {

    private final RestClient restClient;

    public ClientController(@Value("${produit.service.url}") String produitUrl) {
        this.restClient = RestClient.create(produitUrl);
    }

    @GetMapping("/produit/{id}")
    public ResponseEntity<?> getProduit(@PathVariable int id) {
        try {
            Produit p = restClient.get()
                    .uri("/produits/{id}", id)
                    .retrieve()
                    .body(Produit.class);
            return ResponseEntity.ok(p);
        } catch (HttpClientErrorException.NotFound e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Produit " + id + " introuvable");
        } catch (ResourceAccessException e) {
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                    .body("produit-service est indisponible");
        }
    }
}
