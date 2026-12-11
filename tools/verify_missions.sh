#!/usr/bin/env sh
set -eu
cd "$(dirname "$0")/.."
SRC=app/src/main/java/com/example/famous_camera
TEST=app/src/test/java/com/example/famous_camera
OUT=$(mktemp -d)
trap 'rm -rf "$OUT"' EXIT
javac -encoding UTF-8 -source 8 -target 8 -d "$OUT" "$SRC/MissionDefinition.java" "$SRC/MonsterCatalog.java" "$SRC/RescueEngine.java" "$SRC/RescueBoardState.java" "$TEST/RescueMissionVerification.java"
java -cp "$OUT" com.example.famous_camera.RescueMissionVerification
