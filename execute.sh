#!/usr/bin/env bash

echo "" > bench.log
echo "" > benchjson.log

docker rm $(docker ps -a -q)

# use podman, may docker does not recognize this.
docker rmi bench
docker build -v /root/.m2:/root/.m2 -f Dockerfile-jdk17 -t bench
docker rmi $(docker images |grep '<none>' |awk '{print $3}')
docker run -e MAX_SECOND=500 -e MAX_ROUND=100000 bench >> bench.log 2>&1

# get outputs
cat bench.log | grep OUTPUT | awk -FOUTPUT '{print $2}' >> benchjson.log


# use podman, may docker does not recognize this.
docker rmi bench
docker build -v /root/.m2:/root/.m2 -f Dockerfile-jdk8 -t bench
docker rmi $(docker images |grep '<none>' |awk '{print $3}')
docker run -e MAX_SECOND=500 -e MAX_ROUND=100000 bench >> bench.log 2>&1

# get outputs
cat bench.log | grep OUTPUT | awk -FOUTPUT '{print $2}' >> benchjson.log


go run tomd/main.go

git add Readme.md
git commit -m"Update"
git push origin main

