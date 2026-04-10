#!/bin/bash

version=3.5.8

# Step 1: Ensure lib folder exists
mkdir -p lib

# Step 2: Download MariaDB JDBC driver into lib/
curl -L -o lib/mariadb-java-client.jar \
  https://downloads.mariadb.com/Connectors/java/connector-java-$version/mariadb-java-client-$version.jar