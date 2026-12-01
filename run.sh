#!/usr/bin/env bash
#
# Starts the POS terminal. Expects `make build` to have been run first.
#
set -euo pipefail

cd "$(dirname "${BASH_SOURCE[0]}")"

exec "${JAVA:-java}" \
  -Djpos.config.populatorFile="$PWD/conf/jpos.xml" \
  -cp "build/classes:conf:lib/*" \
  com.northwind.pos.PosTerminal "$@"
