package com.example.statistiques;

import java.util.Map;
import org.springframework.web.bind.annotation.*;

@RestController
public class StatsController {

    private final StatsConsumer consumer;

    public StatsController(StatsConsumer consumer) { this.consumer = consumer; }

    @GetMapping("/stats/produits")
    public Map<String, Integer> produits() { return consumer.getCommandesParProduit(); }

    @GetMapping("/stats/ca")
    public Map<String, Double> ca() { return consumer.getCaParMois(); }
}