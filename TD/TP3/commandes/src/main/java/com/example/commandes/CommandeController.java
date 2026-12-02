package com.example.commandes;

import org.springframework.http.ResponseEntity;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/commandes")
public class CommandeController {

    private final KafkaTemplate<String, CommandeEvent> kafkaTemplate;

    public CommandeController(KafkaTemplate<String, CommandeEvent> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    @PostMapping
    public ResponseEntity<String> creerCommande(@RequestBody CommandeEvent commande) {
        kafkaTemplate.send("commandes-creees",
                String.valueOf(commande.getClientId()), commande);
        return ResponseEntity.ok("Commande " + commande.getCommandeId() + " publiée");
    }
}