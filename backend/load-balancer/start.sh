#!/usr/bin/env bash
set -e

docker compose up -d --wait

java -jar ../tracking-service/target/tracking-service-1.0-SNAPSHOT.jar ts1 localhost 7070 http://localhost:8500 &
java -jar ../storer/target/storer-1.0-SNAPSHOT.jar st1 localhost 7071 http://localhost:8500 &
java -jar ../employee-service/target/employee-service-1.0-SNAPSHOT.jar es1 localhost 7072 http://localhost:8500 &
java -jar ../building-service/target/building-service-1.0-SNAPSHOT.jar bs1 localhost 7073 http://localhost:8500 &
java -jar ../schedule-service/target/schedule-service-1.0-SNAPSHOT.jar ss1 localhost 7074 http://localhost:8500 &
java -jar ../reporting-service/target/reporting-service-1.0-SNAPSHOT.jar rs1 localhost 7075 http://localhost:8500 &
java -jar ../employee-admin/target/employee-admin-1.0-SNAPSHOT.jar ea1 localhost 7076 http://localhost:8500 &
java -jar ../building-admin/target/building-admin-1.0-SNAPSHOT.jar ba1 localhost 7077 http://localhost:8500 &
java -jar ../auth-service/target/auth-service-1.0-SNAPSHOT.jar as1 localhost 7078 http://localhost:8500 &
java -jar ../schedule-admin/target/schedule-admin-1.0-SNAPSHOT.jar sa1 localhost 7079 http://localhost:8500 &

wait
