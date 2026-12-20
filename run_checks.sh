#!/usr/bin/env bash
# Compiles the game and its checks and runs them (Linux and macOS).
set -e
cd "$(dirname "$0")"
rm -rf out_test
mkdir -p out_test
javac -sourcepath src -cp lib/jna-5.19.1.jar -d out_test src/app/Main.java test/*.java
java -cp "out_test:lib/jna-5.19.1.jar" --enable-native-access=ALL-UNNAMED CombatCheck
java -cp "out_test:lib/jna-5.19.1.jar" --enable-native-access=ALL-UNNAMED EncounterCheck
