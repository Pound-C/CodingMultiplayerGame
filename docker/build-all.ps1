# Builds the 3 judge images. Requires Docker Desktop to be running.
$ErrorActionPreference = "Stop"
Set-Location $PSScriptRoot

docker build -t leetduel-judge-java ./judge-java
docker build -t leetduel-judge-python ./judge-python
docker build -t leetduel-judge-node ./judge-node

Write-Host "Built: leetduel-judge-java, leetduel-judge-python, leetduel-judge-node"
