#!/bin/sh
# Configure SonarQube par son API : mot de passe admin, jeton d'analyse, quality gate, webhook.
URL=${SONAR_URL:-http://sonarqube:9000}
S=${SECRETS_DIR:-/secrets}
PW=$(cat "$S/sonar_admin_password")

echo "attente de SonarQube..."
i=0
until curl -s "$URL/api/system/status" | grep -q '"status":"UP"'; do
  i=$((i+1)); [ $i -gt 120 ] && echo "SonarQube ne démarre pas" && exit 1; sleep 5
done
curl -s "$URL/api/system/status"; echo

# premier démarrage : admin/admin doit être changé
curl -s -o /dev/null -w "changement du mot de passe admin : %{http_code}\n" -u admin:admin -X POST \
  "$URL/api/users/change_password" --data-urlencode "login=admin" --data-urlencode "previousPassword=admin" --data-urlencode "password=$PW"

api() { curl -s -u "admin:$PW" "$@"; }

if [ ! -s "$S/sonar_token" ]; then
  api -X POST "$URL/api/user_tokens/revoke" --data-urlencode "name=jenkins" >/dev/null
  api -X POST "$URL/api/user_tokens/generate" --data-urlencode "name=jenkins" --data-urlencode "type=GLOBAL_ANALYSIS_TOKEN" \
    | sed -n 's/.*"token":"\([^"]*\)".*/\1/p' | tr -d '\n' > "$S/sonar_token"
fi
[ -s "$S/sonar_token" ] && echo "jeton d'analyse : créé ($(wc -c < "$S/sonar_token") caractères, non affiché)"

# quality gate « sécurité » sur tout le code (et non seulement le code nouveau)
G=TP-SAST
api -o /dev/null -w "quality gate $G : %{http_code}\n" -X POST "$URL/api/qualitygates/create" --data-urlencode "name=$G"
for c in "security_rating GT 1" "security_hotspots_reviewed LT 100" "reliability_rating GT 1" "coverage LT 50"; do
  set -- $c
  api -o /dev/null -w "  condition $1 $2 $3 : %{http_code}\n" -X POST "$URL/api/qualitygates/create_condition" \
    --data-urlencode "gateName=$G" --data-urlencode "metric=$1" --data-urlencode "op=$2" --data-urlencode "error=$3"
done
api -o /dev/null -w "quality gate par défaut : %{http_code}\n" -X POST "$URL/api/qualitygates/set_as_default" --data-urlencode "name=$G"

# webhook : SonarQube prévient Jenkins quand l'analyse est traitée
api "$URL/api/webhooks/list" | grep -q sonarqube-webhook || api -o /dev/null -w "webhook Jenkins : %{http_code}\n" -X POST "$URL/api/webhooks/create" \
  --data-urlencode "name=jenkins" --data-urlencode "url=http://jenkins:8080/sonarqube-webhook/"
echo "configuration terminée"
