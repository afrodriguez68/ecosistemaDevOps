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
        timestamps()
        disableConcurrentBuilds()
        buildDiscarder(logRotator(numToKeepStr: '10'))
    }
    stages {
        stage('Print versions') {
            steps {
                container('git') {
                    sh 'git --version'
                }
                container('golang') {
                    sh 'go version'
                }
                container('snyk') {
                    sh 'snyk --version'
                }
                container('docker') {
                    sh 'docker --version'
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
