def call(Map config) {
    sh """
        sed -i 's|image: .*frontend.*|image: ${config.frontendRepo}:${config.imageTag}|g' docker-compose.yml
        sed -i 's|image: .*backend.*|image: ${config.backendRepo}:${config.imageTag}|g' docker-compose.yml
    """
}
