package com.example.philosophes;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class WorkerTest {

    @Test
    void areteVersUnAutreWorkerCompteSeulementPourMonNoeud() {
        // Arête 1->2, je possède seulement le nœud 1
        Tache t = new Tache("j", 0, List.of(1), List.of(new Arete(1, 2)));

        Map<Integer, Integer> d = Worker.calculerDegres(t);

        assertEquals(1, d.get(1));
        assertFalse(d.containsKey(2));
    }

    @Test
    void noeudIsoleADegreZero() {
        Tache t = new Tache("j", 0, List.of(5), List.of());

        assertEquals(0, Worker.calculerDegres(t).get(5));
    }

    @Test
    void areteInterneComptePourLesDeuxExtremites() {
        Tache t = new Tache("j", 0, List.of(1, 2), List.of(new Arete(1, 2)));

        Map<Integer, Integer> d = Worker.calculerDegres(t);

        assertEquals(1, d.get(1));
        assertEquals(1, d.get(2));
    }
}