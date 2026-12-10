pipeline {
    agent any

    options {
        skipDefaultCheckout()
    }

    environment {
        APP_JAR = 'target/spring-boot-complete-0.0.1-SNAPSHOT.jar'
        NEXUS_URL = 'http://nexus:8081/repository/maven-snapshots/'
    }

    stages {
        stage('Checkout') {
            steps {
                checkout scm
            }
        }

        stage('Build JAR') {
            steps {
                sh 'tr -d "\\r" < mvnw > .jenkins-mvnw'
                sh 'sh ./.jenkins-mvnw -B -ntp clean package'
                archiveArtifacts artifacts: 'target/*.jar', fingerprint: true
            }
        }

        stage('Publish to Nexus') {
            steps {
                withCredentials([usernamePassword(
                    credentialsId: 'nexus-credentials',
                    usernameVariable: 'NEXUS_USER',
                    passwordVariable: 'NEXUS_PASSWORD'
                )]) {
                    sh '''
                        set +x
                        set -eu
                        settings=$(mktemp)
                        trap 'rm -f "$settings"' EXIT

                        cat > "$settings" <<'EOF'
<settings>
    <servers>
        <server>
            <id>nexus-snapshots</id>
            <username>${env.NEXUS_USER}</username>
            <password>${env.NEXUS_PASSWORD}</password>
        </server>
    </servers>
</settings>
EOF

                        sh ./.jenkins-mvnw -B -ntp -s "$settings" \
                          org.apache.maven.plugins:maven-deploy-plugin:3.1.4:deploy-file \
                          -Dfile="$APP_JAR" -DpomFile=pom.xml \
                          -DrepositoryId=nexus-snapshots -Durl="$NEXUS_URL"
                    '''
                }
            }
        }
    }
}