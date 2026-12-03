#!/usr/bin/env bash
# Lance le superviseur (8090) puis les 5 philosophes (8100..8104)
set -e
mvn -q -DskipTests package
JAR=target/philosophes-superviseur-0.0.1.jar

java -jar $JAR --spring.profiles.active=superviseur --server.port=8090 > superviseur.log 2>&1 &
sleep 6
for i in 0 1 2 3 4; do
  java -jar $JAR --spring.profiles.active=philosophe --philosophe.id=$i --server.port=$((8100+i)) > philo$i.log 2>&1 &
done
wait
