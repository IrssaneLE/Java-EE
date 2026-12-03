package com.example.produit;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/produits")
public class ProduitController {

    private final Map<Integer, Produit> produits = new ConcurrentHashMap<>();

    public ProduitController() {
        produits.put(1, new Produit(1, "Ordinateur", 1200));
        produits.put(2, new Produit(2, "Souris", 25));
        produits.put(3, new Produit(3, "Clavier", 60));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Produit> getProduit(@PathVariable int id) {
        Produit p = produits.get(id);
        return p == null ? ResponseEntity.notFound().build() : ResponseEntity.ok(p);
    }

    @PostMapping
    public ResponseEntity<Produit> creerProduit(@RequestBody Produit produit) {
        if (produits.putIfAbsent(produit.id(), produit) != null) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(produit);
    }
}
