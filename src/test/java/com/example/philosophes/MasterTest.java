package com.example.philosophes;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class MasterTest {

    @Test
    void decoupageEtFusionDonnentLesMemesDegresQueLeCalculGlobal() {
        List<Integer> noeuds = List.of(0, 1, 2, 3, 4, 5);
        List<Arete> aretes = List.of(
            new Arete(0, 1), new Arete(1, 2), new Arete(2, 3),
            new Arete(3, 4), new Arete(4, 5), new Arete(5, 0),
            new Arete(0, 3)
        );

        // Référence : un seul Worker traite tout
        Map<Integer, Integer> reference =
            Worker.calculerDegres(new Tache("ref", 0, noeuds, aretes));

        // Découpage en 3 tâches, puis fusion des résultats partiels
        Map<Integer, Integer> fusion = new HashMap<>();
        for (Tache t : Master.decouper("j", noeuds, aretes, 3)) {
            fusion.putAll(Worker.calculerDegres(t));
        }

        assertEquals(reference, fusion);
    }

    @Test
    void chaqueNoeudAUnSeulProprietaire() {
        List<Integer> noeuds = List.of(0, 1, 2, 3, 4, 5, 6);
        List<Tache> taches = Master.decouper("j", noeuds, List.of(), 3);

        int total = taches.stream().mapToInt(t -> t.noeuds().size()).sum();
        assertEquals(noeuds.size(), total);
    }
}