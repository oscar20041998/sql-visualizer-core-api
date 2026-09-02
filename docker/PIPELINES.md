# Jenkins CI/CD Pipeline Configuration Guide

This guide provides Jenkinsfile examples and best practices for setting up CI/CD pipelines in your Jenkins environments.

## Example Jenkinsfile for Maven Project

Create a `Jenkinsfile` in your repository root:

```groovy
pipeline {
    agent any
    
    environment {
        DOCKER_REGISTRY = 'docker.io'
        DOCKER_IMAGE_NAME = 'sqlvisualizer-core-api'
        MAVEN_HOME = '/usr/share/maven'
    }
    
    parameters {
        string(name: 'VERSION', defaultValue: '1.0.0', description: 'Release version')
        choice(name: 'ENVIRONMENT', choices: ['dev', 'stg', 'prd'], description: 'Target environment')
    }
    
    options {
        timestamps()
        timeout(time: 1, unit: 'HOURS')
        buildDiscarder(logRotator(numToKeepStr: '10'))
    }
    
    stages {
        stage('Checkout') {
            steps {
                checkout scm
                sh 'git log --oneline -5'
            }
        }
        
        stage('Build') {
            steps {
                script {
                    echo "Building version: ${params.VERSION}"
                    sh './mvnw clean package -DskipTests -Pproduction'
                }
            }
        }
        
        stage('Test') {
            steps {
                script {
                    sh './mvnw test'
                }
                junit 'target/surefire-reports/*.xml'
            }
        }
        
        stage('Code Quality') {
            steps {
                script {
                    sh './mvnw verify'
                }
            }
        }
        
        stage('Build Docker Image') {
            steps {
                script {
                    def imageTag = "${DOCKER_REGISTRY}/${DOCKER_IMAGE_NAME}:${params.VERSION}"
                    sh "docker build -t ${imageTag} ."
                    sh "docker tag ${imageTag} ${DOCKER_REGISTRY}/${DOCKER_IMAGE_NAME}:latest"
                }
            }
        }
        
        stage('Push to Registry') {
            when {
                branch 'main'
            }
            steps {
                script {
                    withCredentials([usernamePassword(credentialsId: 'docker-credentials', usernameVariable: 'DOCKER_USER', passwordVariable: 'DOCKER_PASS')]) {
                        sh 'echo $DOCKER_PASS | docker login -u $DOCKER_USER --password-stdin'
                        sh "docker push ${DOCKER_REGISTRY}/${DOCKER_IMAGE_NAME}:${params.VERSION}"
                        sh "docker push ${DOCKER_REGISTRY}/${DOCKER_IMAGE_NAME}:latest"
                    }
                }
            }
        }
        
        stage('Deploy') {
            steps {
                script {
                    echo "Deploying to ${params.ENVIRONMENT}"
                    // Add your deployment logic here
                }
            }
        }
    }
    
    post {
        always {
            junit allowEmptyResults: true, testResults: '**/target/surefire-reports/*.xml'
            archiveArtifacts artifacts: 'target/*.jar', allowEmptyArchive: true
            cleanWs()
        }
        
        failure {
            emailext(
                subject: "Build Failed: ${JOB_NAME} - ${BUILD_NUMBER}",
                body: "Build failed. Check console output at ${BUILD_URL}",
                to: '${DEFAULT_RECIPIENTS}'
            )
        }
        
        success {
            echo 'Pipeline succeeded!'
        }
    }
}
```

## Environment-Specific Jenkinsfile

For different configurations per environment, create:
- `Jenkinsfile.dev`
- `Jenkinsfile.stg`
- `Jenkinsfile.prd`

```groovy
// Jenkinsfile.prd - Production Pipeline
pipeline {
    agent any
    
    options {
        timestamps()
        timeout(time: 2, unit: 'HOURS')
        buildDiscarder(logRotator(numToKeepStr: '20'))
    }
    
    environment {
        ENV = 'prd'
        LOG_LEVEL = 'WARN'
    }
    
    stages {
        stage('Approval') {
            steps {
                input message: 'Deploy to Production?', ok: 'Deploy'
            }
        }
        
        stage('Build') {
            steps {
                sh './mvnw clean package -P production'
            }
        }
        
        stage('Security Scan') {
            steps {
                sh 'echo "Running security scans..."'
            }
        }
        
        stage('Deploy') {
            steps {
                sh 'echo "Deploying to production..."'
            }
        }
    }
}
```

## Jenkins Shared Libraries

Create reusable pipeline code in `vars/` directory:

```groovy
// vars/mavenBuild.groovy
def call(Map config) {
    sh """
        ./mvnw clean package \
        -DskipTests=${config.skipTests ?: false} \
        -Pprofile=${config.profile ?: 'dev'} \
        -Dversion=${config.version ?: 'latest'}
    """
}
```

## Webhook Configuration

Setup automatic builds on Git push:

1. In Jenkins: Manage Jenkins → System → GitHub
2. Set GitHub server URL and credentials
3. In your repository: Settings → Webhooks
4. Add Jenkins webhook URL:
   ```
   http://jenkins-dev:8080/github-webhook/
   ```

## Docker Multi-Stage Build Example

```dockerfile
# Stage 1: Build
FROM maven:3.9-eclipse-temurin-21 AS builder
WORKDIR /build
COPY . .
RUN mvn clean package -DskipTests

# Stage 2: Runtime
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY --from=builder /build/target/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
```

## Performance Tips

1. **Cache Dependencies**:
   ```groovy
   stage('Build') {
       steps {
           sh './mvnw clean package -o'  // Use offline mode
       }
   }
   ```

2. **Parallel Stages**:
   ```groovy
   stage('Tests') {
       parallel {
           stage('Unit Tests') {
               steps { sh './mvnw test' }
           }
           stage('Integration Tests') {
               steps { sh './mvnw verify' }
           }
       }
   }
   ```

3. **Agent Labels**:
   ```groovy
   agent {
       node {
           label 'docker && linux'
       }
   }
   ```

## Monitoring & Logging

- Access Jenkins logs: `docker logs jenkins-dev`
- View build logs: Click on build → Console Output
- Pipeline metrics: Jenkins Dashboard → Build Queue
- Prometheus metrics: `http://localhost:8080/metrics`

## Troubleshooting Pipeline Issues

1. **Build fails on dependencies**:
   ```bash
   docker exec jenkins-dev rm -rf /var/jenkins_home/.m2/repository
   ```

2. **Docker socket access issues**:
   ```bash
   docker exec jenkins-dev docker ps
   ```

3. **Memory issues**:
   - Increase JAVA_OPTS in docker-compose.yml
   - Monitor with: `docker stats`
