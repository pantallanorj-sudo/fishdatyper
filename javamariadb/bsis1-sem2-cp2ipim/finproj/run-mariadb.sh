#!/bin/bash

until mysqladmin -hlocalhost -P3306 -uroot -pGinuel123c++ ping --silent 2>/dev/null; do
    echo "Waiting for MariaDB..."
    sleep 1
done
echo "MariaDB is ready!"

mariadb -hlocalhost -P3306 -uroot -pGinuel123c++ < down.sql
mariadb -hlocalhost -P3306 -uroot -pGinuel123c++ < up.sql
./run.sh LoginSeeder

./run.sh "$@"
