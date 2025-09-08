def call(Map config) {
    stage('Push to Registry') {
        docker.withRegistry('https://index.docker.io/v1/', config.dockerCredentialsId) {
            sh "docker push ${config.frontendRepo}:${config.imageTag}"
            sh "docker push ${config.backendRepo}:${config.imageTag}"
        }
    }
    
    stage('Update Compose') {
        sh """
            sed -i 's|image: .*frontend.*|image: ${config.frontendRepo}:${config.imageTag}|g' docker-compose.yml
            sed -i 's|image: .*backend.*|image: ${config.backendRepo}:${config.imageTag}|g' docker-compose.yml
        """
    }
    
    stage('Deploy') {
        sh """
            echo "updated docker-compose.yml to deployment directory"
            cp docker-compose.yml ${config.deploymentPath}
            
            cd ${config.deploymentPath}
            docker compose down
            docker compose pull
            docker compose up -d
            cd -
        """
    }
}
