#!/bin/sh
set -eu

: "${PRIMARY_HOST:?Defina PC1_IP no .env}"
: "${REPLICATION_PASSWORD:?Defina POSTGRES_REPLICATION_PASSWORD no .env}"

umask 077
rm -f /tmp/replicacao.pgpass
escaped_password=$(printf '%s' "$REPLICATION_PASSWORD" | sed 's/[\\:]/\\&/g')
printf '%s:5434:replication:replicador:%s\n' \
  "$PRIMARY_HOST" "$escaped_password" > /tmp/replicacao.pgpass
chown postgres:postgres /tmp/replicacao.pgpass

if [ ! -s "$PGDATA/PG_VERSION" ]; then
  backup_dir=$(mktemp -d /var/lib/postgresql/data/basebackup.XXXXXX)
  chown postgres:postgres "$backup_dir"

  gosu postgres pg_basebackup \
    -d "host=$PRIMARY_HOST port=5434 user=replicador passfile=/tmp/replicacao.pgpass" \
    -D "$backup_dir" -X stream -R -w

  mv "$backup_dir" "$PGDATA"
fi

exec gosu postgres postgres
