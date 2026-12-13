#!/bin/bash
set -e

if [ ! -d /data/databases/neo4j ]; then
  echo "[neo4j-init] loading system.dump..."
  neo4j-admin database load system --from-path=/init --overwrite-destination=true
  echo "[neo4j-init] loading neo4j.dump..."
  neo4j-admin database load neo4j --from-path=/init --overwrite-destination=true
else
  echo "[neo4j-init] database exists, skip"
fi
