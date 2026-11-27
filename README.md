
| Rôle (profil) | Classe | Port utilisé par le script |
|---|---|---|
| `monitor` (monitor-service) | `Monitor.java` | 8080 |
| `superviseur` (supervisor-service) | `Superviseur.java` (utilise `Fourchettes.java`) | 8090 |
| `philosophe` (philosopher-service), N instances | `Philosophe.java` | 8100 + i |

Autres fichiers : `Evenement.java` (message envoyé au moniteur), `static/index.html` (tableau de bord),
`FourchettesTest.java` (jeu de tests), `RAPPORT.md` (explications et failles).

## Lancer

```bash
./lancer.sh
```

| Scénarios
|---|---|
| `libre` | plusieurs philosophes mangent en même temps (normal, pas de fourchette) |
| `naif` | anomalies : deux voisins mangent en même temps |
| `naif-interblocage` | tout le monde a faim, plus personne ne mange |
| `verrou` | plus d'anomalie, mais l'interblocage reste |
| `deux` | ni anomalie ni interblocage |


Terminal à part

```bash
curl localhost:8080/etat           # état de chaque philosophe
curl localhost:8080/historique     # événements triés par horloge logique
curl localhost:8080/anomalies      # voisins qui mangent en même temps
```

## Tests

```bash
mvn test
```

Les tests sont dans `FourchettesTest.java` : trois failles de la version naïve, puis la version avec verrou.
