def call() {
    sh 'trivy fs --format json --output filesystem-scan-report.json .'
}
