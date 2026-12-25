#!/bin/bash
# Compile puis lance l'application (Linux / macOS)
mkdir -p out && javac -encoding UTF-8 -d out src/*.java && java -cp out Main
