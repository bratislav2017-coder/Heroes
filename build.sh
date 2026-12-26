#!/bin/sh
set -eu
cd "$(dirname "$0")"
lib=libs/heroes_task_lib-1.0-SNAPSHOT.jar
mkdir -p build dist
out=$(mktemp -d build/classes.XXXXXX)
javac --release 17 -encoding UTF-8 -cp "$lib" -d "$out" src/programs/*.java
jar cf build/heroes.jar -C "$out" programs
javac --release 17 -encoding UTF-8 -cp "build/heroes.jar:$lib" -d "$out" tests/*.java
java -cp "build/heroes.jar:$lib:$out" Checks
cp build/heroes.jar dist/heroes_student_task.jar
