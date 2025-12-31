pipeline {
    agent any
    
    // Environment variables for the pipeline
    environment {
        ANGULAR_APP_NAME = 'movie-booking-frontend'
        BACKEND_APP_NAME = 'movie-booking-backend'
        DOCKER_REGISTRY = 'docker.io'
        DOCKER_IMAGE_FRONTEND = "${DOCKER_REGISTRY}/moviebooking/frontend"
        DOCKER_IMAGE_BACKEND = "${DOCKER_REGISTRY}/moviebooking/backend"
        NODE_VERSION = '18'
        JAVA_VERSION = '17'
        MAVEN_HOME = '/usr/share/maven'
        ANGULAR_CLI_VERSION = '17'
    }
    
    // Pipeline options
    options {
        buildDiscarder(logRotator(numToKeepStr: '10'))
        timestamps()
        timeout(time: 1, unit: 'HOURS')
        disableConcurrentBuilds()
    }
    
    // Build tools configuration
    tools {
        nodejs 'NodeJS-18'
        maven 'Maven-3.9'
        jdk 'JDK-17'
    }
    
    // Pipeline stages
    stages {
        
        // Stage 1: Checkout source code from Git SCM
        stage('Checkout') {
            steps {
                echo 'Checking out source code from Git repository...'
                checkout scm
                // Alternative: checkout from specific repository
                // git branch: 'main', url: 'https://github.com/username/movie-booking.git'
            }
        }
        
        // Stage 2: Install dependencies for Angular frontend
        stage('Install Frontend Dependencies') {
            steps {
                echo 'Installing Angular frontend dependencies...'
                dir('src') {
                    sh '''
                        npm install -g @angular/cli@${ANGULAR_CLI_VERSION}
                        npm install
                    '''
                }
            }
        }
        
        // Stage 3: Build Angular frontend
        stage('Build Frontend') {
            steps {
                echo 'Building Angular application...'
                sh '''
                    npm run build -- --configuration=production
                '''
            }
            post {
                success {
                    echo 'Frontend build successful!'
                    archiveArtifacts artifacts: 'dist/**/*', fingerprint: true
                }
                failure {
                    echo 'Frontend build failed!'
                }
            }
        }
        
        // Stage 4: Run Angular unit tests
        stage('Frontend Unit Tests') {
            steps {
                echo 'Running Angular unit tests...'
                sh '''
                    npm run test -- --watch=false --browsers=ChromeHeadless --code-coverage
                '''
            }
            post {
                always {
                    // Publish test results
                    publishHTML(target: [
                        allowMissing: true,
                        alwaysLinkToLastBuild: true,
                        keepAll: true,
                        reportDir: 'coverage',
                        reportFiles: 'index.html',
                        reportName: 'Angular Coverage Report'
                    ])
                }
            }
        }
        
        // Stage 5: Build Java backend with Maven
        stage('Build Backend') {
            steps {
                echo 'Building Java backend with Maven...'
                dir('backend') {
                    sh '''
                        mvn clean compile
                        mvn package -DskipTests
                    '''
                }
            }
            post {
                success {
                    echo 'Backend build successful!'
                    archiveArtifacts artifacts: 'backend/target/*.war', fingerprint: true
                }
            }
        }
        
        // Stage 6: Run backend tests
        stage('Backend Unit Tests') {
            steps {
                echo 'Running backend unit tests...'
                dir('backend') {
                    sh 'mvn test'
                }
            }
            post {
                always {
                    // Publish JUnit test results
                    junit allowEmptyResults: true, testResults: 'backend/target/surefire-reports/*.xml'
                }
            }
        }
        
        // Stage 7: Code Quality Analysis with SonarQube (optional)
        stage('Code Quality Analysis') {
            when {
                branch 'main'
            }
            steps {
                echo 'Running SonarQube analysis...'
                withSonarQubeEnv('SonarQube') {
                    sh '''
                        # Frontend analysis
                        npm run sonar
                        
                        # Backend analysis
                        cd backend && mvn sonar:sonar
                    '''
                }
            }
        }
        
        // Stage 8: Build Docker images
        stage('Build Docker Images') {
            parallel {
                stage('Build Frontend Image') {
                    steps {
                        echo 'Building frontend Docker image...'
                        sh '''
                            docker build -t ${DOCKER_IMAGE_FRONTEND}:${BUILD_NUMBER} -f Dockerfile.frontend .
                            docker tag ${DOCKER_IMAGE_FRONTEND}:${BUILD_NUMBER} ${DOCKER_IMAGE_FRONTEND}:latest
                        '''
                    }
                }
                stage('Build Backend Image') {
                    steps {
                        echo 'Building backend Docker image...'
                        sh '''
                            docker build -t ${DOCKER_IMAGE_BACKEND}:${BUILD_NUMBER} -f Dockerfile.backend ./backend
                            docker tag ${DOCKER_IMAGE_BACKEND}:${BUILD_NUMBER} ${DOCKER_IMAGE_BACKEND}:latest
                        '''
                    }
                }
            }
        }
        
        // Stage 9: Push Docker images to registry
        stage('Push Docker Images') {
            when {
                branch 'main'
            }
            steps {
                echo 'Pushing Docker images to registry...'
                withCredentials([usernamePassword(
                    credentialsId: 'docker-hub-credentials',
                    usernameVariable: 'DOCKER_USER',
                    passwordVariable: 'DOCKER_PASS'
                )]) {
                    sh '''
                        echo $DOCKER_PASS | docker login -u $DOCKER_USER --password-stdin
                        docker push ${DOCKER_IMAGE_FRONTEND}:${BUILD_NUMBER}
                        docker push ${DOCKER_IMAGE_FRONTEND}:latest
                        docker push ${DOCKER_IMAGE_BACKEND}:${BUILD_NUMBER}
                        docker push ${DOCKER_IMAGE_BACKEND}:latest
                    '''
                }
            }
        }
        
        // Stage 10: Deploy to AWS EC2 (Task 9: AWS, EC2, SSH Connection)
        stage('Deploy to AWS EC2') {
            when {
                branch 'main'
            }
            steps {
                echo 'Deploying to AWS EC2 instance...'
                withCredentials([sshUserPrivateKey(
                    credentialsId: 'aws-ec2-ssh-key',
                    keyFileVariable: 'SSH_KEY',
                    usernameVariable: 'SSH_USER'
                )]) {
                    sh '''
                        # SSH into EC2 and deploy
                        ssh -i $SSH_KEY -o StrictHostKeyChecking=no $SSH_USER@${EC2_HOST} << 'EOF'
                            # Pull latest images
                            docker pull ${DOCKER_IMAGE_FRONTEND}:latest
                            docker pull ${DOCKER_IMAGE_BACKEND}:latest
                            
                            # Stop existing containers
                            docker-compose down || true
                            
                            # Start new containers
                            docker-compose up -d
                            
                            # Health check
                            sleep 10
                            curl -f http://localhost:4200 || exit 1
                            curl -f http://localhost:8080/api/movies || exit 1
                            
                            echo "Deployment successful!"
EOF
                    '''
                }
            }
        }
        
        // Stage 11: Integration tests
        stage('Integration Tests') {
            when {
                branch 'main'
            }
            steps {
                echo 'Running integration tests...'
                sh '''
                    # Run E2E tests
                    npm run e2e || true
                '''
            }
        }
        
        // Stage 12: Cleanup
        stage('Cleanup') {
            steps {
                echo 'Cleaning up...'
                sh '''
                    # Remove unused Docker images
                    docker image prune -f || true
                    
                    # Clean workspace
                    npm cache clean --force || true
                '''
            }
        }
    }
    
    // Post-build actions
    post {
        always {
            echo 'Pipeline execution completed.'
            // Clean workspace
            cleanWs()
        }
        success {
            echo 'Pipeline succeeded!'
            // Send success notification
            // slackSend channel: '#deployments', color: 'good', message: "Build ${BUILD_NUMBER} succeeded!"
        }
        failure {
            echo 'Pipeline failed!'
            // Send failure notification
            // slackSend channel: '#deployments', color: 'danger', message: "Build ${BUILD_NUMBER} failed!"
        }
        unstable {
            echo 'Pipeline is unstable.'
        }
    }
}
