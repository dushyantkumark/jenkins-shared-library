def call(Map config) {
    def timestamp = new Date().format('yyyy-MM-dd-HH-mm-ss')
    
    withCredentials([aws(credentialsId: config.awsCredentialsId)]) {
        ['filesystem-scan-report.json', 'frontend-scan-report.json', 'backend-scan-report.json'].each { file ->
            sh """
                docker run --rm \
                    -e AWS_ACCESS_KEY_ID=\$AWS_ACCESS_KEY_ID \
                    -e AWS_SECRET_ACCESS_KEY=\$AWS_SECRET_ACCESS_KEY \
                    -e AWS_DEFAULT_REGION=${config.awsRegion} \
                    -v \$(pwd):/workspace \
                    amazon/aws-cli s3 cp /workspace/${file} s3://${config.s3Bucket}/jenkins-chattingo-app-scanning/${file.replace('.json','')}-${timestamp}.json
            """
        }
        
        def urls = generatePresignedUrls(config, timestamp)
        displayScanUrls(urls)
        archiveScanUrls(urls)
    }
}

def generatePresignedUrls(config, timestamp) {
    def filesystemUrl = sh(
        script: """docker run --rm \
            -e AWS_ACCESS_KEY_ID=\$AWS_ACCESS_KEY_ID \
            -e AWS_SECRET_ACCESS_KEY=\$AWS_SECRET_ACCESS_KEY \
            -e AWS_DEFAULT_REGION=${config.awsRegion} \
            amazon/aws-cli s3 presign s3://${config.s3Bucket}/jenkins-chattingo-app-scanning/filesystem-scan-report-${timestamp}.json --expires-in 300""",
        returnStdout: true
    ).trim()
    
    def frontendUrl = sh(
        script: """docker run --rm \
            -e AWS_ACCESS_KEY_ID=\$AWS_ACCESS_KEY_ID \
            -e AWS_SECRET_ACCESS_KEY=\$AWS_SECRET_ACCESS_KEY \
            -e AWS_DEFAULT_REGION=${config.awsRegion} \
            amazon/aws-cli s3 presign s3://${config.s3Bucket}/jenkins-chattingo-app-scanning/frontend-scan-report-${timestamp}.json --expires-in 300""",
        returnStdout: true
    ).trim()
    
    def backendUrl = sh(
        script: """docker run --rm \
            -e AWS_ACCESS_KEY_ID=\$AWS_ACCESS_KEY_ID \
            -e AWS_SECRET_ACCESS_KEY=\$AWS_SECRET_ACCESS_KEY \
            -e AWS_DEFAULT_REGION=${config.awsRegion} \
            amazon/aws-cli s3 presign s3://${config.s3Bucket}/jenkins-chattingo-app-scanning/backend-scan-report-${timestamp}.json --expires-in 300""",
        returnStdout: true
    ).trim()
    
    return [filesystem: filesystemUrl, frontend: frontendUrl, backend: backendUrl]
}

def displayScanUrls(urls) {
    echo "=== SCAN RESULTS URLS (Valid for 5 minutes) ==="
    echo "Filesystem Scan: ${urls.filesystem}"
    echo "Frontend Scan: ${urls.frontend}"
    echo "Backend Scan: ${urls.backend}"
}

def archiveScanUrls(urls) {
    writeFile file: 'scan-urls.txt', text: """Filesystem Scan: ${urls.filesystem}
Frontend Scan: ${urls.frontend}
Backend Scan: ${urls.backend}
Generated: ${new Date()}
Expires: 5 minutes"""
}
