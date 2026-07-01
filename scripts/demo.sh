#!/usr/bin/env bash
set -euo pipefail
BASE_URL="${BASE_URL:-http://localhost:8085}"

echo "== ingest sample legacy supplier rows =="
curl -s -X POST "$BASE_URL/api/admin/ingest/samples" | head -c 400
echo
echo
echo "== golden record for legacy supplier 004821 =="
curl -s "$BASE_URL/api/suppliers/legacy/004821" | head -c 800
echo
