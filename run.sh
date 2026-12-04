#!/bin/sh
cd "$(dirname "$0")"
mkdir -p out
find src -name "*.java" > out/sources.txt
javac -encoding UTF-8 -d out @out/sources.txt
status=$?
rm -f out/sources.txt
if [ $status -ne 0 ]; then
    exit $status
fi
java -cp out timetable.Main "$@"
