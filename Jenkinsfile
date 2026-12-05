pipeline {
    agent any

    environment {
        DOCKERHUB_REPO = 'wejdenechroud/backend-app'
        MYSQL_NETWORK = 'backend-network'
    }

    stages {
        stage('Checkout') {
            steps {
                git branch: 'main',
                    url: 'https://github.com/wejdeneChroud/Chroud_Wejdene.git'
            }
        }

        stage('Build & Test Maven') {
            steps {
                sh '''
                    set -eu

                    docker network inspect "$MYSQL_NETWORK" >/dev/null 2>&1 || \
                        docker network create "$MYSQL_NETWORK"

                    docker rm -f mysql-test >/dev/null 2>&1 || true

                    docker run -d \
                        --name mysql-test \
                        --network "$MYSQL_NETWORK" \
                        -p 3307:3306 \
                        --health-cmd="mysqladmin ping -h 127.0.0.1 -uroot -proot --silent" \
                        --health-interval=5s \
                        --health-timeout=5s \
                        --health-retries=30 \
                        -e MYSQL_ROOT_PASSWORD=root \
                        -e MYSQL_DATABASE=test_db \
                        mysql:8.0

                    echo "Waiting for test MySQL..."

                    for attempt in $(seq 1 60); do
                        status=$(docker inspect --format='{{.State.Health.Status}}' mysql-test)

                        if [ "$status" = "healthy" ]; then
                            break
                        fi

                        if [ "$status" = "unhealthy" ]; then
                            docker logs mysql-test
                            exit 1
                        fi

                        sleep 2
                    done

                    if [ "$(docker inspect --format='{{.State.Health.Status}}' mysql-test)" != "healthy" ]; then
                        docker logs mysql-test
                        exit 1
                    fi

                    export SPRING_DATASOURCE_URL='jdbc:mysql://localhost:3307/test_db?createDatabaseIfNotExist=true'
                    export SPRING_DATASOURCE_USERNAME=root
                    export SPRING_DATASOURCE_PASSWORD=root

                    mvn clean package
                '''
            }

            post {
                always {
                    sh 'docker rm -f mysql-test || true'
                }
            }
        }

        stage('Docker Build') {
            steps {
                sh 'docker build -t backend-app:latest .'
            }
        }

        stage('Docker Push') {
            steps {
                withCredentials([
                    usernamePassword(
                        credentialsId: 'dockerhub-credentials',
                        usernameVariable: 'DOCKERHUB_USER',
                        passwordVariable: 'DOCKERHUB_TOKEN'
                    )
                ]) {
                    sh '''
                        set -eu

                        echo "$DOCKERHUB_TOKEN" | docker login \
                            -u "$DOCKERHUB_USER" --password-stdin

                        docker tag backend-app:latest "$DOCKERHUB_REPO:latest"

                        docker push "$DOCKERHUB_REPO:latest"

                        docker logout
                    '''
                }
            }
        }

        stage('Deploy MySQL') {
            steps {
                sh '''
                    set -eu

                    docker network inspect "$MYSQL_NETWORK" >/dev/null 2>&1 || \
                        docker network create "$MYSQL_NETWORK"

                    docker volume create mysql_data >/dev/null

                    if docker ps -a --format '{{.Names}}' | grep -qx mysql; then
                        if ! docker ps --format '{{.Names}}' | grep -qx mysql; then
                            docker start mysql
                        fi

                        docker network connect "$MYSQL_NETWORK" mysql 2>/dev/null || true
                    else
                        docker run -d \
                            --name mysql \
                            --network "$MYSQL_NETWORK" \
                            --restart unless-stopped \
                            -e MYSQL_ROOT_PASSWORD=root \
                            -e MYSQL_DATABASE=test_db \
                            -v mysql_data:/var/lib/mysql \
                            mysql:8.0
                    fi

                    echo "Waiting for production MySQL..."

                    for attempt in $(seq 1 60); do
                        if docker exec mysql mysqladmin ping \
                            -h 127.0.0.1 -uroot -proot --silent >/dev/null 2>&1; then
                            break
                        fi
                        sleep 2
                    done

                    docker exec mysql mysqladmin ping \
                        -h 127.0.0.1 -uroot -proot --silent
                '''
            }
        }

        stage('Deploy Backend') {
            steps {
                withCredentials([
                    usernamePassword(
                        credentialsId: 'dockerhub-credentials',
                        usernameVariable: 'DOCKERHUB_USER',
                        passwordVariable: 'DOCKERHUB_TOKEN'
                    )
                ]) {
                    sh '''
                        set -eu

                        echo "$DOCKERHUB_TOKEN" | docker login \
                            -u "$DOCKERHUB_USER" --password-stdin

                        docker rm -f backend-app || true

                        docker pull "$DOCKERHUB_REPO:latest"

                        docker run -d \
                            --name backend-app \
                            --network "$MYSQL_NETWORK" \
                            --restart unless-stopped \
                            -p 8081:8080 \
                            -e SPRING_DATASOURCE_URL='jdbc:mysql://mysql:3306/test_db?createDatabaseIfNotExist=true' \
                            -e SPRING_DATASOURCE_USERNAME=root \
                            -e SPRING_DATASOURCE_PASSWORD=root \
                            "$DOCKERHUB_REPO:latest"

                        docker logout
                    '''
                }
            }
        }

        stage('Verify Deployment') {
            steps {
                sh '''
                    set -eu

                    echo "Waiting for Spring Boot..."

                    for attempt in $(seq 1 60); do
                        if docker logs backend-app 2>&1 | grep -q 'Started BackendApplication'; then
                            break
                        fi

                        if [ "$(docker inspect -f '{{.State.Running}}' backend-app)" != "true" ]; then
                            docker logs backend-app
                            exit 1
                        fi

                        sleep 2
                    done

                    if ! docker logs backend-app 2>&1 | grep -q 'Started BackendApplication'; then
                        docker logs backend-app
                        exit 1
                    fi

                    echo "Backend started successfully."

                    docker ps

                    docker logs --tail=100 backend-app
                '''
            }
        }
    }
}

