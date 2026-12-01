package com.example.philosophes;

import java.util.ArrayList;
import java.util.List;

public class Master {

    public static List<Tache> decouper(String jobId, List<Integer> noeuds,
                                       List<Arete> aretes, int nbTaches) {
        List<List<Integer>> noeudsParTache = new ArrayList<>();
        List<List<Arete>> aretesParTache = new ArrayList<>();
        for (int i = 0; i < nbTaches; i++) {
            noeudsParTache.add(new ArrayList<>());
            aretesParTache.add(new ArrayList<>());
        }

        // Règle 1 : un seul propriétaire par nœud
        for (int n : noeuds) {
            noeudsParTache.get(n % nbTaches).add(n);
        }

        // Règle 2 : l'arête va à la tâche de chacune de ses extrémités
        for (Arete a : aretes) {
            int tDe = a.de() % nbTaches;
            int tVers = a.vers() % nbTaches;
            aretesParTache.get(tDe).add(a);
            if (tVers != tDe) {
                aretesParTache.get(tVers).add(a);
            }
        }

        List<Tache> taches = new ArrayList<>();
        for (int i = 0; i < nbTaches; i++) {
            taches.add(new Tache(jobId, i, noeudsParTache.get(i), aretesParTache.get(i)));
        }
        return taches;
    }
}