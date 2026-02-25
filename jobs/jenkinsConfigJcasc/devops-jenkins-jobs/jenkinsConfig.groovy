folder('ENTREGAUNISABANA') {
    displayName('ENTREGAUNISABANA')
    description('Folder to store Jenkins Configuration Jobs')
}

pipelineJob('ENTREGAUNISABANA/CI-CD-Pipeline') {
    displayName('CI-CD-Pipeline')
    description('Pipeline para CI/CD de la aplicación de ejemplo')

    definition {
        cps {
            sandbox(true)
            script('''
pipeline {
    agent { label 'CI' }
    options {
        disableConcurrentBuilds()
        buildDiscarder(logRotator(numToKeepStr: '10'))
    }
    stages {
        stage('Clone repository') {
            steps {
                container('git') {
                    sh '''
                        rm -rf example
                        git clone --branch main --single-branch https://github.com/afrodriguez68/example.git
                    '''
                }
            }
        }

        stage('Build with Go') {
            steps {
                container('golang') {
                    dir('example') {
                        sh 'go build ./...'
                    }
                }
            }
        }

        stage('Sonar analysis') {
            steps {
                container('sonarqube') {
                    dir('example') {
                        sh '''
                            sonar-scanner \
                              -Dsonar.projectKey=example \
                              -Dsonar.sources=. \
                              -Dsonar.working.directory=/tmp/.scannerwork-${BUILD_NUMBER} \
                              -Dsonar.host.url="http://sonarqube-service:9000" \
                              -Dsonar.token="squ_142adcee849833556b31b931378e0600d0d28787"
                        '''
                    }
                }
            }
        }

        stage('Build and Push Docker image') {
            steps {
                                container('kaniko') {
                    withCredentials([usernamePassword(credentialsId: 'dockerhub-creds', usernameVariable: 'DOCKERHUB_USER', passwordVariable: 'DOCKERHUB_TOKEN')]) {
                        dir('example') {
                            sh '''
                                IMAGE_NAME="docker.io/afrodriguez68/example"
                                IMAGE_TAG="${BUILD_NUMBER}"

                                echo "Publishing image to ${IMAGE_NAME}:${IMAGE_TAG} and ${IMAGE_NAME}:latest"

                                mkdir -p /kaniko/.docker
                                printf '%s' '{"auths":{"https://index.docker.io/v1/":{"username":"'"${DOCKERHUB_USER}"'","password":"'"${DOCKERHUB_TOKEN}"'"}}}' > /kaniko/.docker/config.json

                                /kaniko/executor \
                                  --context "${PWD}" \
                                  --dockerfile "${PWD}/Dockerfile" \
                                  --destination "${IMAGE_NAME}:${IMAGE_TAG}" \
                                  --destination "${IMAGE_NAME}:latest"

                                echo "Push completed for ${IMAGE_NAME}:${IMAGE_TAG}"
                            '''
                        }
                    }
                }
            }
        }
    }
}
            ''')
        }
    }

    logRotator {
        numToKeep(10)
    }
}
