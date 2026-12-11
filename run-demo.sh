#!/usr/bin/env sh
set -eu
cd "$(dirname "$0")"
export DB_PASSWORD="${DB_PASSWORD:-bg123}"
export CLUB_DEMO=true
exec mvn spring-boot:run
