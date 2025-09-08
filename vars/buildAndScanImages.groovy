def call(Map config) {
    stage('Image Build') {
        sh "docker build --no-cache -t ${config.frontendRepo}:${config.imageTag} ./frontend"
        sh "docker build --no-cache -t ${config.backendRepo}:${config.imageTag} ./backend"
    }
    
    stage('Filesystem Scan') {
        sh 'trivy fs --format json --output filesystem-scan-report.json .'
    }
    
    stage('Image Scan') {
        sh "trivy image --format json --output frontend-scan-report.json ${config.frontendRepo}:${config.imageTag}"
        sh "trivy image --format json --output backend-scan-report.json ${config.backendRepo}:${config.imageTag}"
    }
}
