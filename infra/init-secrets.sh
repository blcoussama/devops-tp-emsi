#!/bin/sh
# Crée les secrets locaux (jamais dans Git). Dossier : $SECRETS_DIR, ou infra/secrets.
D=${SECRETS_DIR:-$(dirname "$0")/secrets}
mkdir -p "$D"
genere() { [ -s "$D/$1" ] || printf 'Tp-%s9!' "$(head -c 24 /dev/urandom | base64 | tr -dc 'A-Za-z0-9' | head -c 16)" > "$D/$1"; }
genere sonar_admin_password
genere jenkins_admin_password
[ -f "$D/sonar_token" ] || : > "$D/sonar_token"
[ -f "$D/slack_token" ] || : > "$D/slack_token"
echo "secrets prêts dans $D (mots de passe dans les fichiers *_password)"
