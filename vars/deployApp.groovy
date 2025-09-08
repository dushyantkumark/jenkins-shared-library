def call(Map config) {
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
