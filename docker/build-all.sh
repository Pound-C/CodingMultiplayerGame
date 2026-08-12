#!/bin/sh
# Builds the 3 judge images. Requires Docker to be running.
set -e
cd "$(dirname "$0")"

docker build -t leetduel-judge-java ./judge-java
docker build -t leetduel-judge-python ./judge-python
docker build -t leetduel-judge-node ./judge-node

echo "Built: leetduel-judge-java, leetduel-judge-python, leetduel-judge-node"
