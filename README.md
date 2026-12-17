# TP SonarQube — SonarQubePipeLine-BelcadiOussama
BELCADI Oussama — travail individuel · EMSI Tanger, 5DDSIT 26-27 · Module DevOps

> ⚠️ Application **volontairement vulnérable** (TP). À exécuter uniquement en local, jamais à déployer.

Pipeline : Checkout → Compilation → Tests et couverture → FindSecBugs → SonarQube → Quality Gate → Package.
Rapport : [docs/Rapport_TP_SonarQube_BELCADI_Oussama.pdf](docs/Rapport_TP_SonarQube_BELCADI_Oussama.pdf)

## Lancer
```bash
bash infra/init-secrets.sh
docker compose -f infra/docker-compose.yml up -d sonarqube
docker compose -f infra/docker-compose.yml --profile setup run --rm setup
docker compose -f infra/docker-compose.yml up -d --build jenkins   # http://localhost:8080
```

## Résultat
Build **UNSTABLE** : la quality gate refuse le code (attendu). 27 problèmes de sécurité, 1 de fiabilité, couverture 63 %.

| Faille introduite | Détectée par |
|---|---|
| Injection SQL (/users, /login) | SonarQube + FindSecBugs |
| XSS réfléchi (/search) | FindSecBugs |
| XSS stocké (commentaires, th:utext) | Non détectée |
| Injection de commande (/ping) | FindSecBugs |
| Traversée de répertoires (/files) | FindSecBugs |
| XXE (import XML) | FindSecBugs |
| Empreinte MD5 des mots de passe | SonarQube + FindSecBugs |
| Jeton avec java.util.Random | SonarQube + FindSecBugs |
| Chiffrement AES en mode ECB | SonarQube + FindSecBugs |
| Clé de chiffrement écrite dans le code | SonarQube |
| Certificats TLS tous acceptés | SonarQube + FindSecBugs |
| CORS ouvert à toutes les origines | SonarQube + FindSecBugs |
| Cookie sans HttpOnly ni Secure | SonarQube |
| Mot de passe écrit dans les journaux | Non détectée |
| Mot de passe de base en clair (application.yml) | Non détectée |

## Captures
### Étapes du pipeline
![Étapes du pipeline](docs/captures/j_pipeline.png)

### Build #4
![Build #4](docs/captures/j_build.png)

### Journal
![Journal](docs/captures/j_console.png)

### Quality gate SonarQube
![Quality gate SonarQube](docs/captures/s_dashboard.png)

### Problèmes détectés
![Problèmes détectés](docs/captures/s_issues.png)

### XSS
![XSS](docs/captures/s_xss.png)

### Injection SQL
![Injection SQL](docs/captures/s_sqli.png)
