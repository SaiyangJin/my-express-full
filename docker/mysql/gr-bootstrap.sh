#!/bin/bash
set -euo pipefail

HOST="mysql-gr-1"
USER="root"
PASS="root"
MYSQL="mysql -h ${HOST} -u${USER} -p${PASS}"

echo "[gr-bootstrap] waiting for ${HOST}..."
for i in $(seq 1 60); do
  if ${MYSQL} -e "SELECT 1" >/dev/null 2>&1; then
    break
  fi
  sleep 2
done
${MYSQL} -e "SELECT 1" >/dev/null

echo "[gr-bootstrap] ensure recovery user..."
${MYSQL} <<'SQL'
CREATE USER IF NOT EXISTS 'repl'@'%' IDENTIFIED BY 'repl';
GRANT REPLICATION SLAVE, CONNECTION_ADMIN, GROUP_REPLICATION_STREAM ON *.* TO 'repl'@'%';
FLUSH PRIVILEGES;
SQL

ONLINE=$(${MYSQL} -N -e "SELECT COUNT(*) FROM performance_schema.replication_group_members WHERE MEMBER_STATE='ONLINE'" 2>/dev/null || echo 0)
if [ "${ONLINE}" = "0" ]; then
  echo "[gr-bootstrap] bootstrap group on gr1..."
  ${MYSQL} -e "SET GLOBAL group_replication_bootstrap_group=ON;" || true
  ${MYSQL} -e "START GROUP_REPLICATION;" || true
  ${MYSQL} -e "SET GLOBAL group_replication_bootstrap_group=OFF;" || true
fi

echo "[gr-bootstrap] wait for ONLINE..."
ok=0
for i in $(seq 1 30); do
  STATE=$(${MYSQL} -N -e "SELECT MEMBER_STATE FROM performance_schema.replication_group_members LIMIT 1" 2>/dev/null || true)
  if [ "${STATE}" = "ONLINE" ]; then
    ok=1
    break
  fi
  sleep 2
done
if [ "${ok}" != "1" ]; then
  echo "[gr-bootstrap] group is not ONLINE"
  ${MYSQL} -e "SELECT * FROM performance_schema.replication_group_members" || true
  exit 1
fi

if ! ${MYSQL} -N -e "SHOW DATABASES LIKE 'my-express-user'" | grep -q "my-express-user"; then
  echo "[gr-bootstrap] import my-express-user..."
  ${MYSQL} < /init/01-my-express-user.sql
fi

if ! ${MYSQL} -N -e "SHOW DATABASES LIKE 'xxl_job'" | grep -q "xxl_job"; then
  echo "[gr-bootstrap] import xxl_job..."
  ${MYSQL} < /init/02-xxl-job.sql
fi

echo "[gr-bootstrap] done"
