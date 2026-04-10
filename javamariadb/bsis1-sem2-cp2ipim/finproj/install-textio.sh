#!/bin/bash

# Create lib directory in current working directory
mkdir -p lib

# Download TextIO.java from David Eck's official source (Hobart and William Smith Colleges)
echo "Downloading TextIO.java..."
curl -L -o lib/TextIO.java "https://math.hws.edu/eck/cs124/javanotes3/source/TextIO.java"

# Compile TextIO.java to create TextIO.class in lib directory
echo "Compiling TextIO.java..."
cd lib && javac TextIO.java && cd ..

# Verify the class file was created
if [ -f "lib/TextIO.class" ]; then
    echo "✓ TextIO.class successfully created in lib/"
    echo "  Location: $(pwd)/lib/TextIO.class"
    echo ""
    echo "To use in your Java programs:"
    echo "  1. Keep your .java files in the same directory as lib/TextIO.class, OR"
    echo "  2. Add lib/ to your classpath: javac -cp lib:. YourProgram.java"
    echo "  3. Import by using: TextIO.getln(), TextIO.putln(), etc."
else
    echo "✗ Failed to compile TextIO.java"
    exit 1
fi

