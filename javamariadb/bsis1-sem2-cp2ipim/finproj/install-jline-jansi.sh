#!/bin/bash

# install-typing-game-deps.sh
# Downloads JLine3 and Jansi to ./lib/ for your typing game

set -e

LIB_DIR="./lib"
JLINE_VERSION="3.30.0"
JANSI_VERSION="2.4.2"

# Create lib directory
mkdir -p "$LIB_DIR"
cd "$LIB_DIR"
rm -rf jline*jar

echo "Downloading JLine3 $JLINE_VERSION..."
curl -L -o "jline-$JLINE_VERSION.jar" \
    "https://repo1.maven.org/maven2/org/jline/jline/$JLINE_VERSION/jline-$JLINE_VERSION.jar"

echo "Downloading Jansi $JANSI_VERSION..."
curl -L -o "jansi-$JANSI_VERSION.jar" \
    "https://repo1.maven.org/maven2/org/fusesource/jansi/jansi/$JANSI_VERSION/jansi-$JANSI_VERSION.jar"

echo ""
echo "✓ Downloaded to $LIB_DIR/:"
ls -lh *.jar

echo ""
echo "Compile with:"
echo "  javac -cp \"lib/*:.\" YourGame.java"
echo ""
echo "Run with:"
echo "  java -cp \"lib/*:.\" YourGame"

pkg update && pkg upgrade
pkg install termux-exec
pkg install libandroid-support

