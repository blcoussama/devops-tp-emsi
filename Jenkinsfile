// TP : intégration Slack — le pipeline prévient le canal #jenkins au démarrage, au succès et à l'échec
def etape = 'initialisation'

pipeline {
    agent any

    options {
        timestamps()
        disableConcurrentBuilds()
    }

    parameters {
        booleanParam(name: 'SIMULER_ECHEC', defaultValue: false,
                description: "Fait échouer le pipeline pour vérifier la notification d'échec")
    }

    environment {
        CANAL = '#jenkins'
    }

    stages {
        stage('Notification de démarrage') {
            steps {
                slackSend channel: env.CANAL, color: '#439FE0',
                        message: ":rocket: *${env.JOB_NAME}* #${env.BUILD_NUMBER} démarre (<${env.BUILD_URL}|ouvrir>)"
            }
        }

        stage('Checkout') {
            steps {
                script { etape = 'Checkout' }
                checkout scm
            }
        }

        stage('Compilation') {
            steps {
                script { etape = 'Compilation' }
                sh 'mvn -B -ntp clean compile'
            }
        }

        stage('Tests') {
            steps {
                script { etape = 'Tests' }
                sh 'mvn -B -ntp verify'
                script {
                    if (params.SIMULER_ECHEC) {
                        error('Échec simulé à la demande (paramètre SIMULER_ECHEC)')
                    }
                }
            }
            post {
                always {
                    script {
                        def r = junit 'target/surefire-reports/*.xml'
                        env.RESUME_TESTS = "${r.passCount}/${r.totalCount} tests réussis"
                    }
                }
            }
        }

        stage('Package') {
            steps {
                script { etape = 'Package' }
                sh 'mvn -B -ntp package -DskipTests'
                archiveArtifacts artifacts: 'target/*.jar', fingerprint: true
            }
        }
    }

    post {
        success {
            slackSend channel: env.CANAL, color: 'good',
                    message: ":white_check_mark: *${env.JOB_NAME}* #${env.BUILD_NUMBER} réussi en ${currentBuild.durationString.replace(' and counting', '')} — ${env.RESUME_TESTS} (<${env.BUILD_URL}console|journal>)"
        }
        failure {
            slackSend channel: env.CANAL, color: 'danger',
                    message: ":x: *${env.JOB_NAME}* #${env.BUILD_NUMBER} en échec à l'étape *${etape}* (<${env.BUILD_URL}console|journal>)"
        }
        unstable {
            slackSend channel: env.CANAL, color: 'warning',
                    message: ":warning: *${env.JOB_NAME}* #${env.BUILD_NUMBER} instable (<${env.BUILD_URL}console|journal>)"
        }
    }
}
