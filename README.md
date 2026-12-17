# TP DevOps — SonarQube et Slack
BELCADI Oussama — travail individuel · EMSI Tanger, 5DDSIT 26-27 · Module DevOps

> ⚠️ Application **volontairement vulnérable** (TP). À exécuter uniquement en local, jamais à déployer.

| TP | Branche |
|---|---|
| Analyse SAST avec SonarQube | [`SonarQubePipeLine-BelcadiOussama`](../../tree/SonarQubePipeLine-BelcadiOussama) |
| Intégration Slack | [`SlackPipeLine-BelcadiOussama`](../../tree/SlackPipeLine-BelcadiOussama) |

Chaque branche contient son `Jenkinsfile`, ses captures d'exécution (dans son README) et son rapport (`docs/`).

## Lancer
```bash
bash infra/init-secrets.sh
docker compose -f infra/docker-compose.yml up -d sonarqube
docker compose -f infra/docker-compose.yml --profile setup run --rm setup
docker compose -f infra/docker-compose.yml up -d --build jenkins   # http://localhost:8080
```
