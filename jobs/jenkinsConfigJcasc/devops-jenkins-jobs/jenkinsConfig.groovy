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
                              -Dsonar.token="squ_4f76217a43959cd7e4a4f7b59d7b77e1c503535c"
                        '''
                    }
                }
            }
        }

        stage('Snyk analysis') {
            steps {
                container('snyk') {
                    withCredentials([string(credentialsId: 'snyk-token', variable: 'SNYK_TOKEN')]) {
                        dir('example') {
                            sh '''
                                test -n "${SNYK_TOKEN}"

                                # snyk/snyk:docker no siempre trae Go; se instala para analizar go.mod
                                if ! command -v go >/dev/null 2>&1; then
                                  if command -v apk >/dev/null 2>&1; then
                                    apk add --no-cache go
                                  elif command -v apt-get >/dev/null 2>&1; then
                                    apt-get update && apt-get install -y golang
                                  else
                                    echo "Go no esta disponible en este contenedor y no se pudo instalar"
                                    exit 1
                                  fi
                                fi

                                go version
                                snyk --version

                                                                # Algunos repos traen `go 1.23.0`; Snyk (via go list) espera `go 1.23`
                                                                CURRENT_GO_VERSION="$(awk '/^go /{print $2; exit}' go.mod)"
                                                                if echo "${CURRENT_GO_VERSION}" | grep -Eq '^[0-9]+[.][0-9]+[.][0-9]+$'; then
                                                                    NORMALIZED_GO_VERSION="${CURRENT_GO_VERSION%.*}"
                                                                    awk -v newgo="${NORMALIZED_GO_VERSION}" 'BEGIN{done=0} /^go / && !done {$0="go " newgo; done=1} {print}' go.mod > go.mod.tmp
                                                                    mv go.mod.tmp go.mod
                                                                fi

                                snyk test --file=go.mod --package-manager=gomodules
                                                                snyk monitor --file=go.mod --package-manager=gomodules --project-name=devops-lab-micro --target-reference=laboratorio
                            '''
                        }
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
