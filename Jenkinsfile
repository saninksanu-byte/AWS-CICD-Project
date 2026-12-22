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

        stage('Backend Build') {
            steps {
                sh 'mvn -f backend/pom.xml clean compile'
            }
        }

        stage('Backend Test') {
            steps {
                sh 'mvn -f backend/pom.xml test'
            }
        }

        stage('Backend Package') {
            steps {
                sh 'mvn -f backend/pom.xml package'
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
                sh 'java -jar target/aws-cicd-project-1.0-SNAPSHOT.jar'
            }
        }

        stage('Backend Deploy') {
            steps {
                sh '''
                pkill -f '[b]ackend-0.0.1-SNAPSHOT.jar' || true

                sleep 2

                nohup java -jar backend/target/backend-0.0.1-SNAPSHOT.jar \
                > /tmp/aws-cicd-backend.log 2>&1 < /dev/null &

                for attempt in $(seq 1 30); do
                    if curl -fsS http://localhost:8081/api/health; then
                        echo "Backend deployment successful!"
                        exit 0
                    fi
                    sleep 2
                done

                echo "Backend deployment failed!"
                cat /tmp/aws-cicd-backend.log
                exit 1
                '''
            }
        }
    }

    post {
        success {
            echo 'CI/CD Pipeline Successful!'

            sh """
            cat > /var/www/html/status.json <<EOF
{
  "project": "AWS CI/CD Project",
  "buildNumber": "${env.BUILD_NUMBER}",
  "buildStatus": "SUCCESS",
  "deploymentStatus": "SUCCESS",
  "message": "Build ${env.BUILD_NUMBER} completed successfully"
}
EOF
            """

            slackSend(
                channel: 'C0CSAJ09M3L',
                color: 'good',
                message: "SUCCESS: ${env.JOB_NAME} #${env.BUILD_NUMBER} completed successfully. ${env.BUILD_URL}"
            )
        }

        failure {
            echo 'CI/CD Pipeline Failed!'

            sh """
            cat > /var/www/html/status.json <<EOF
{
  "project": "AWS CI/CD Project",
  "buildNumber": "${env.BUILD_NUMBER}",
  "buildStatus": "FAILURE",
  "deploymentStatus": "FAILURE",
  "message": "Build ${env.BUILD_NUMBER} failed"
}
EOF
            """

            slackSend(
                channel: 'C0CSAJ09M3L',
                color: 'danger',
                message: "FAILURE: ${env.JOB_NAME} #${env.BUILD_NUMBER} failed. ${env.BUILD_URL}"
            )
        }
    }
}
```