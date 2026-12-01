package com.example.philosophes;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class Worker {

    public static Map<Integer, Integer> calculerDegres(Tache tache) {
        Set<Integer> miens = new HashSet<>(tache.noeuds());
        Map<Integer, Integer> degres = new HashMap<>();

        for (int n : miens) {
            degres.put(n, 0);
        }

        for (Arete a : tache.aretes()) {
            if (miens.contains(a.de())) {
                degres.merge(a.de(), 1, Integer::sum);
            }
            if (miens.contains(a.vers())) {
                degres.merge(a.vers(), 1, Integer::sum);
            }
        }
        return degres;
    }
}