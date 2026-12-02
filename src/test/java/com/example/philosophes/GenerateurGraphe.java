package com.example.philosophes;

import java.util.*;

public class GenerateurGraphe {

    public static Map<String, Object> generer(int nbNoeuds, int aretesParNoeud, long seed) {
        Random rnd = new Random(seed);
        List<Integer> noeuds = new ArrayList<>();
        for (int i = 0; i < nbNoeuds; i++) noeuds.add(i);

        List<Map<String, Integer>> aretes = new ArrayList<>();
        for (int i = 0; i < nbNoeuds; i++) {
            for (int k = 0; k < aretesParNoeud; k++) {
                int j = rnd.nextInt(nbNoeuds);
                if (j != i) {
                    Map<String, Integer> a = new LinkedHashMap<>();
                    a.put("de", i);
                    a.put("vers", j);
                    aretes.add(a);
                }
            }
        }
        Map<String, Object> graphe = new HashMap<>();
        graphe.put("noeuds", noeuds);
        graphe.put("aretes", aretes);
        return graphe;
    }
}