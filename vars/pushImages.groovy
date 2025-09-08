def call(Map config) {
    docker.withRegistry('https://index.docker.io/v1/', config.dockerCredentialsId) {
        sh "docker push ${config.frontendRepo}:${config.imageTag}"
        sh "docker push ${config.backendRepo}:${config.imageTag}"
    }
}
