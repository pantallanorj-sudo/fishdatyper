#!/bin/bash
mkdir -p lib

# TextIO & SLF4J (Keep these)
curl -L "https://repo1.maven.org/maven2/org/beryx/text-io/3.4.1/text-io-3.4.1.jar" -o "lib/text-io.jar"
curl -L "https://repo1.maven.org/maven2/org/slf4j/slf4j-api/1.7.36/slf4j-api-1.7.36.jar" -o "lib/slf4j-api.jar"
curl -L "https://repo1.maven.org/maven2/org/slf4j/slf4j-simple/1.7.36/slf4j-simple-1.7.36.jar" -o "lib/slf4j-simple.jar"

# DELETE JLine 3 if it's there
rm -f lib/*jline*.jar

# DOWNLOAD JLine 2 (The one TextIO actually wants)
echo "Downloading JLine 2.14.2..."
curl -L "https://repo1.maven.org/maven2/jline/jline/2.14.2/jline-2.14.2.jar" -o "lib/jline-2.jar"

echo "Done. Try running your game now!"

