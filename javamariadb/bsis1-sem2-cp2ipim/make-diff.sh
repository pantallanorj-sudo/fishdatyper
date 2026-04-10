#!/bin/bash
diff_file=diff.html

git diff --no-index --color fishdadb-rj.sql fishdadb.sql | aha > $diff_file

port=$(shuf -i 49152-65535 -n 1)

termux-open-url "http://localhost:$port/$diff_file"

php -S localhost:$port
