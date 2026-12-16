// TP : intégration SonarQube — analyse SAST dans un pipeline CI
pipeline {
    agent any

    options {
        timestamps()
        disableConcurrentBuilds()
    }

    stages {
        stage('Checkout') {
            steps {
                checkout scm
            }
        }

        stage('Compilation') {
            steps {
                sh 'mvn -B -ntp clean compile'
            }
        }

        stage('Tests et couverture') {
            steps {
                sh 'mvn -B -ntp verify'
            }
            post {
                always {
                    junit 'target/surefire-reports/*.xml'
                }
            }
        }

        // SonarQube Community n'analyse pas les flux de données : FindSecBugs cherche XSS, injections, XXE…
        stage('Analyse SAST (FindSecBugs)') {
            steps {
                sh 'mvn -B -ntp compile spotbugs:spotbugs'
                // chemins relatifs au projet, pour que SonarQube rattache les alertes aux fichiers
                sh 'sed -i -E \'s#"uri"[[:space:]]*:[[:space:]]*"ma/#"uri":"src/main/java/ma/#g\' target/spotbugsSarif.json'
                archiveArtifacts artifacts: 'target/spotbugsSarif.json'
            }
        }

        stage('Analyse SAST (SonarQube)') {
            steps {
                withSonarQubeEnv('sonarqube') {
                    sh 'mvn -B -ntp sonar:sonar -Dsonar.projectKey=devops-tp -Dsonar.projectName="TP DevOps - BELCADI Oussama" -Dsonar.sarifReportPaths=target/spotbugsSarif.json'
                }
            }
        }

        stage('Quality Gate') {
            steps {
                timeout(time: 5, unit: 'MINUTES') {
                    script {
                        def gate = waitForQualityGate()
                        echo "Quality Gate : ${gate.status}"
                        if (gate.status != 'OK') {
                            // attendu ici : le code est volontairement vulnérable
                            unstable("Quality Gate en échec : ${gate.status}")
                        }
                    }
                }
            }
        }

        stage('Package') {
            steps {
                sh 'mvn -B -ntp package -DskipTests'
                archiveArtifacts artifacts: 'target/*.jar', fingerprint: true
            }
        }
    }
}
