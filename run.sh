#!/bin/sh
set -eu
mvn -q package
exec java -cp target/classes hospital.Main
