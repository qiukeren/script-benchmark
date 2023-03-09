#!/usr/bin/env bash

# use podman, may docker does not recognize this.
docker rmi bench
docker build . -t bench
docker run -e MAX_SECOND=500 -e MAX_ROUND=100000 bench > bench.log 2>&1

# get outputs
cat bench.log | grep OUTPUT | awk -FOUTPUT '{print $2}' > benchjson.log

git add Readme.md
git commit -m"Update"
git push origin main

