package com.example.philosophes;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class MasterClientTest {

    @Test
    void deuxWorkersDonnentLeMemeResultatQueLeCalculLocal() throws Exception {
        List<Integer> noeuds = List.of(0, 1, 2, 3, 4, 5);
        List<Arete> aretes = List.of(
            new Arete(0, 1), new Arete(1, 2), new Arete(2, 3),
            new Arete(3, 4), new Arete(4, 5), new Arete(5, 0),
            new Arete(0, 3)
        );

        Map<Integer, Integer> attendu =
            Worker.calculerDegres(new Tache("ref", 0, noeuds, aretes));

        MasterClient master = new MasterClient(
            List.of("http://localhost:8081", "http://localhost:8082"));

        assertEquals(attendu, master.calculerDegres("j1", noeuds, aretes));
    }
    
    @Test
    void unWorkerMortEstContourne() throws Exception {
        List<Integer> noeuds = List.of(0, 1, 2, 3);
        List<Arete> aretes = List.of(new Arete(0, 1), new Arete(2, 3), new Arete(1, 2));

        Map<Integer, Integer> attendu =
            Worker.calculerDegres(new Tache("ref", 0, noeuds, aretes));

        // 9999 : aucun Worker n'écoute dessus
        MasterClient master = new MasterClient(
            List.of("http://localhost:9999", "http://localhost:8081"));

        assertEquals(attendu, master.calculerDegres("j2", noeuds, aretes));
    }
}