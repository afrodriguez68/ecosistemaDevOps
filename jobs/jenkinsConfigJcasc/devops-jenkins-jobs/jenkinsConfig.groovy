folder('JenkinsConfig') {
    displayName('JenkinsConfig')
    description('Folder to store Jenkins Configuration Jobs')
}

pipelineJob('JenkinsConfig/validate-repo') {
    displayName('validate-repo')
    description('Validates base repository structure for DevOps setup')

    definition {
        cps {
            sandbox(true)
            script('''
pipeline {
  agent { label 'jenkins-agent' }
  options {
    timestamps()
    disableConcurrentBuilds()
    buildDiscarder(logRotator(numToKeepStr: '10'))
  }
  stages {
    stage('Validate repo structure') {
      steps {
        sh ''' + "'''" + '''
          set -e
          test -d k8s
          test -d dockerImgs/jenkins
          test -f dockerImgs/jenkins/jcasc/seedJob.yaml
          echo "Estructura del repositorio validada"
        ''' + "'''" + '''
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

pipelineJob('JenkinsConfig/example-hello') {
    displayName('example-hello')
    description('Example pipeline: basic smoke test')

    definition {
        cps {
            sandbox(true)
            script('''
pipeline {
  agent { label 'jenkins-agent' }
  options {
    timestamps()
    disableConcurrentBuilds()
  }
  stages {
    stage('Hello') {
      steps {
        echo 'Hola desde Jenkins Job DSL'
      }
    }
    stage('Env') {
      steps {
        sh ''' + "'''" + '''
          set -e
          echo "Workspace: $WORKSPACE"
          uname -a
        ''' + "'''" + '''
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

pipelineJob('JenkinsConfig/example-repo-summary') {
    displayName('example-repo-summary')
    description('Example pipeline: checkout and repository summary')

    definition {
        cps {
            sandbox(true)
            script('''
pipeline {
  agent { label 'jenkins-agent' }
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
    stage('Summary') {
      steps {
        sh ''' + "'''" + '''
          set -e
          echo "Branch: $(git rev-parse --abbrev-ref HEAD || true)"
          echo "Commit: $(git log -1 --oneline || true)"
          echo "Top-level contents:"
          ls -la
        ''' + "'''" + '''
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
