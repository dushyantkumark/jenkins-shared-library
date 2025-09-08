def call(Map config) {
    sh "trivy image --format json --output frontend-scan-report.json ${config.frontendRepo}:${config.imageTag}"
    sh "trivy image --format json --output backend-scan-report.json ${config.backendRepo}:${config.imageTag}"
}
