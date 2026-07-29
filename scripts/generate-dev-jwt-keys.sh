#!/usr/bin/env bash
# Generates a local RSA key pair for the dev JWT issuer (POST /auth/dev-token).
# Never commit the output — .secrets/ is gitignored. This is a development-only
# convenience per the constitution's "Menor Privilégio na Autenticação" principle:
# signing secrets must never live in version control.
set -euo pipefail

cd "$(dirname "$0")/.."
mkdir -p .secrets

if [ -f .secrets/privateKey.pem ]; then
  echo "[showtime] .secrets/privateKey.pem already exists — skipping generation"
  exit 0
fi

openssl genpkey -algorithm RSA -pkeyopt rsa_keygen_bits:2048 -out .secrets/privateKey.pem
openssl rsa -pubout -in .secrets/privateKey.pem -out .secrets/publicKey.pem
chmod 600 .secrets/privateKey.pem

echo "[showtime] Dev JWT key pair generated at .secrets/"
