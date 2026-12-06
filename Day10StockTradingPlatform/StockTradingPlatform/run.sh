#!/bin/bash
# Compile and run (Linux / macOS). Requires JDK 17+.
cd "$(dirname "$0")"
mkdir -p out
javac -cp lib/sqlite-jdbc.jar -d out $(find src -name "*.java") || exit 1
java -cp "out:lib/sqlite-jdbc.jar" com.stocksim.Main
