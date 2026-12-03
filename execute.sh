#!/usr/bin/env bash

echo "" > bench.log
echo "" > benchjson.log

docker rm $(docker ps -a -q)

# JDK19 only：旧矩阵 + 引擎评估合并为同一份 jar
docker rmi bench
docker build -v /root/.m2:/root/.m2 -f Dockerfile-jdk19 -t bench .
docker run -e MAX_SECOND=500 -e MAX_ROUND=100000 bench >> bench.log 2>&1
docker ps -a
docker images

docker rmi $(docker images |grep '<none>' |awk '{print $3}')

# get outputs
cat bench.log | grep OUTPUT | awk -FOUTPUT '{print $2}' >> benchjson.log

go run tomd/main.go

git add Readme.md
git commit -m"Update"
git push origin main
