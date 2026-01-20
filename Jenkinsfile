pipeline {
    agent any

    tools {
        maven 'Maven'
        jdk 'JDK17'
    }

    parameters {
        choice(name: 'TEST_SUITE', choices: ['all', 'web', 'api', 'mobile'], description: 'Select test suite to run')
        choice(name: 'ENVIRONMENT', choices: ['staging', 'qa', 'dev'], description: 'Select test environment')
        booleanParam(name: 'RUN_BROWSERSTACK', defaultValue: false, description: 'Run mobile tests on BrowserStack')
    }

    environment {
        BROWSERSTACK_USERNAME = credentials('browserstack-username')
        BROWSERSTACK_ACCESS_KEY = credentials('browserstack-access-key')
    }

    stages {
        stage('Checkout') {
            steps {
                checkout scm
            }
        }

        stage('Build') {
            steps {
                bat 'mvn clean compile -q'
            }
        }

        stage('Run Web Tests') {
            when {
                expression { params.TEST_SUITE == 'all' || params.TEST_SUITE == 'web' }
            }
            steps {
                bat "mvn test -DsuiteXmlFile=src/test/resources/web-tests.xml -Denv=${params.ENVIRONMENT}"
            }
            post {
                always {
                    junit 'target/surefire-reports/*.xml'
                }
            }
        }

        stage('Run API Tests') {
            when {
                expression { params.TEST_SUITE == 'all' || params.TEST_SUITE == 'api' }
            }
            steps {
                bat "mvn test -DsuiteXmlFile=src/test/resources/api-tests.xml -Denv=${params.ENVIRONMENT}"
            }
            post {
                always {
                    junit 'target/surefire-reports/*.xml'
                }
            }
        }

        stage('Run Mobile Tests') {
            when {
                expression { params.TEST_SUITE == 'all' || params.TEST_SUITE == 'mobile' }
            }
            steps {
                bat "mvn test -DsuiteXmlFile=src/test/resources/mobile-tests.xml -Denv=${params.ENVIRONMENT}"
            }
            post {
                always {
                    junit 'target/surefire-reports/*.xml'
                }
            }
        }

        stage('Generate Allure Report') {
            steps {
                allure([
                    includeProperties: false,
                    jdk: '',
                    properties: [],
                    reportBuildPolicy: 'ALWAYS',
                    results: [[path: 'allure-results']]
                ])
            }
        }
    }

    post {
        always {
            archiveArtifacts artifacts: 'target/surefire-reports/**/*', allowEmptyArchive: true
            cleanWs()
        }
        success {
            echo 'Tests completed successfully!'
        }
        failure {
            echo 'Tests failed. Check the reports for details.'
        }
    }
}
