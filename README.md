# TP Intégration Slack — SlackPipeLine-BelcadiOussama
BELCADI Oussama — travail individuel · EMSI Tanger, 5DDSIT 26-27 · Module DevOps

> ⚠️ Application **volontairement vulnérable** (TP). À exécuter uniquement en local, jamais à déployer.

Le pipeline notifie le canal `#jenkins` au démarrage, au succès et à l'échec (paramètre `SIMULER_ECHEC` pour le tester).
Rapport : [docs/Rapport_TP_Slack_BELCADI_Oussama.pdf](docs/Rapport_TP_Slack_BELCADI_Oussama.pdf)

## Lancer
```bash
bash infra/init-secrets.sh
docker compose -f infra/docker-compose.yml up -d sonarqube
docker compose -f infra/docker-compose.yml --profile setup run --rm setup
docker compose -f infra/docker-compose.yml up -d --build jenkins   # http://localhost:8080
```

Jeton Slack (`xoxb-…`) : à placer dans `infra/secrets/slack_token` (ignoré par Git), puis redémarrer Jenkins.

## Captures
### Messages dans Slack
![Messages dans Slack](docs/captures/slack_canal.png)

### Étapes : succès puis échec
![Étapes : succès puis échec](docs/captures/k_pipeline.png)

### Journal du build réussi
![Journal du build réussi](docs/captures/k_console_ok.png)

### Journal du build en échec
![Journal du build en échec](docs/captures/k_console_ko.png)
