#!/usr/bin/env bash
# Lance les 5 philosophes distribués (ports 8100..8104)
set -e
mvn -q -DskipTests package
JAR=target/philosophes-distribue-0.0.1.jar
for i in 0 1 2 3 4; do
  java -jar $JAR --philosophe.id=$i --server.port=$((8100+i)) > philo$i.log 2>&1 &
done
wait
