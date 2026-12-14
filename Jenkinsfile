```groovy
pipeline {
    agent any

    environment {
        SONAR_TOKEN = credentials('SONAR_TOKEN')
    }

    stages {
        stage('Git Checkout') {
            steps {
                checkout scm
            }
        }

        stage('Build') {
            steps {
                sh 'mvn clean compile'
            }
        }

        stage('Test') {
            steps {
                sh 'mvn test'
            }
        }

        stage('Package') {
            steps {
                sh 'mvn package'
            }
        }

        stage('SonarQube Analysis') {
            steps {
                sh '''
                mvn verify org.sonarsource.scanner.maven:sonar-maven-plugin:sonar \
                -Dsonar.projectKey=saninksanu-byte_AWS-CICD-Project \
                -Dsonar.organization=saninksanu-byte \
                -Dsonar.token=$SONAR_TOKEN
                '''
            }
        }

        stage('Upload to S3') {
            steps {
                sh '''
                aws s3 cp target/aws-cicd-project-1.0-SNAPSHOT.jar \
                s3://aws-cicd-artifacts-sanin-2026-1214/
                '''
            }
        }

        stage('Deploy to EC2') {
            steps {
                sh '''
                java -jar target/aws-cicd-project-1.0-SNAPSHOT.jar
                '''
            }
        }
    }

    post {
        success {
            echo 'Build, Test, SonarQube Analysis, S3 Upload and EC2 Deployment Successful!'
        }

        failure {
            echo 'CI/CD Pipeline Failed!'
        }
    }
}
```
