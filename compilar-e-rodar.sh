#!/bin/sh

cd "$(dirname "$0")"

mkdir -p out

javac -encoding UTF-8 -cp "lib/postgresql-42.7.15.jar" \
    -d out $(find src -name '*.java') &&
java -cp "out:lib/postgresql-42.7.15.jar" view.Main
