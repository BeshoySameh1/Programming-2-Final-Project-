#!/bin/sh
set -eu
mvn -q package
exec java -cp target/classes com.careflow.Main
