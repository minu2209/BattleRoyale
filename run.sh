#!/usr/bin/env bash
# Compiles the game and starts it (Linux and macOS). Extra arguments go to the game:
#   ./run.sh              menu
#   ./run.sh dungeon      straight into the dungeon
#   ./run.sh match        straight into the console match
#   ./run.sh plain        no colours and no ANSI codes (add it to any of the above)
set -e
cd "$(dirname "$0")"
rm -rf out
mkdir -p out
javac -sourcepath src -cp lib/jna-5.19.1.jar -d out src/app/Main.java
java -cp "out:lib/jna-5.19.1.jar" --enable-native-access=ALL-UNNAMED app.Main "$@"
