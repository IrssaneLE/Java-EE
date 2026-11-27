#!/usr/bin/env bash
# ./lancer.sh <scenario> [N]
#scenarios possibles :
#   libre               partie 1   philosophes gâtés (pas de superviseur)
#   naif                partie 2   superviseur sans verrou, une fourchette à la fois
#   naif-interblocage   partie 2   pareil + pause entre les deux fourchettes -> interblocage
#   verrou              partie 3.2 verrou, mais toujours une fourchette à la fois -> interblocage
#   deux                partie 3.2 verrou + les deux fourchettes demandées d'un coup

set -e
cd "$(dirname "$0")"

SCENARIO="${1:-deux}"
N="${2:-5}"

case "$SCENARIO" in
  libre)             MODE=libre;       VERROU=false; PAUSE_SUP=0;  PAUSE_PHILO=0;   VERIF=false ;;
  naif)              MODE=une_par_une; VERROU=false; PAUSE_SUP=10; PAUSE_PHILO=0;   VERIF=true ;;
  naif-interblocage) MODE=une_par_une; VERROU=false; PAUSE_SUP=10; PAUSE_PHILO=300; VERIF=true ;;
  verrou)            MODE=une_par_une; VERROU=true;  PAUSE_SUP=0;  PAUSE_PHILO=300; VERIF=true ;;
  deux)              MODE=deux;        VERROU=true;  PAUSE_SUP=0;  PAUSE_PHILO=0;   VERIF=true ;;
  *) echo "Scénario inconnu : $SCENARIO"; exit 1 ;;
esac

mvn -q -DskipTests package
JAR=target/philosophes-0.0.1.jar

mkdir -p logs
PIDS=""
trap 'kill $PIDS 2>/dev/null' EXIT

java -jar $JAR --spring.profiles.active=monitor --server.port=8080 \
  --monitor.n=$N --monitor.verifier-voisins=$VERIF > logs/monitor.log 2>&1 &
PIDS="$PIDS $!"

if [ "$MODE" != "libre" ]; then
  java -jar $JAR --spring.profiles.active=superviseur --server.port=8090 \
    --superviseur.n=$N --superviseur.verrou=$VERROU --superviseur.pause=$PAUSE_SUP > logs/superviseur.log 2>&1 &
  PIDS="$PIDS $!"
fi

sleep 8   # le temps que le moniteur et le superviseur démarrent

for ((i = 0; i < N; i++)); do
  java -jar $JAR --spring.profiles.active=philosophe --server.port=$((8100 + i)) \
    --philosophe.id=$i --philosophe.n=$N --philosophe.mode=$MODE --philosophe.pause=$PAUSE_PHILO \
    > logs/philosophe$i.log 2>&1 &
  PIDS="$PIDS $!"
done

echo "Scénario '$SCENARIO' lancé."
wait
