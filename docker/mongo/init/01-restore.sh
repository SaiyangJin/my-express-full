#!/bin/bash
set -e

if [ ! -f /data/db/.my_express_seeded ]; then
  echo "[mongo-init] restoring my_express..."
  mongorestore --archive=/docker-entrypoint-initdb.d/my_express.archive.gz --gzip --drop
  touch /data/db/.my_express_seeded
fi
