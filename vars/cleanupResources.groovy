def call(Map config) {
    // Archive scan files
    archiveArtifacts artifacts: 'filesystem-scan-report.json,frontend-scan-report.json,backend-scan-report.json,scan-urls.txt', allowEmptyArchive: true
    
    // Cleanup old scan files
    sh '''
        echo "Cleaning up old scan reports..."
        find . -maxdepth 1 -type f \\( -name "*scan*.json" -o -name "*scan*.txt" \\) ! -newer scan-urls.txt -exec rm -f {} +
    '''
    
    // Remove unused Docker images
    sh """
        echo "Cleaning up unused Docker images..."
        docker image prune -af --filter "until=24h" || true
        
        docker images --format "{{.Repository}}:{{.Tag}}" | grep chattingo-app | grep -v ":${config.imageTag}" | xargs -r docker rmi -f || true
    """
}
