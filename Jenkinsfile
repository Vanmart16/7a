pipeline {
    agent any
    options { skipDefaultCheckout(true) }
    stages {
        stage('Checkout') {
            steps { checkout scm }
        }
        stage('Build') {
            steps {
                script {
                    if (isUnix()) { sh 'mvn -B clean compile' }
                    else { bat 'mvn -B clean compile' }
                }
            }
        }
        stage('Test') {
            steps {
                script {
                    if (isUnix()) { sh 'mvn -B test' }
                    else { bat 'mvn -B test' }
                }
            }
            post { always { junit 'target/surefire-reports/TEST-*.xml' } }
        }
        stage('Deliver') {
            steps {
                script {
                    if (isUnix()) { sh 'java -cp target/classes Main' }
                    else { bat 'java -cp target/classes Main' }
                }
                archiveArtifacts artifacts: 'resultado.txt', fingerprint: true
            }
        }
    }
}
