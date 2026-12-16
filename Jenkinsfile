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

        stage('Analyse SAST (SonarQube)') {
            steps {
                withSonarQubeEnv('sonarqube') {
                    sh 'mvn -B -ntp sonar:sonar -Dsonar.projectKey=devops-tp -Dsonar.projectName="TP DevOps - BELCADI Oussama"'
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
