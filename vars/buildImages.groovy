def call(Map config) {
    sh "docker build --no-cache -t ${config.frontendRepo}:${config.imageTag} ./frontend"
    sh "docker build --no-cache -t ${config.backendRepo}:${config.imageTag} ./backend"
}
