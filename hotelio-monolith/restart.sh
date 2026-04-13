docker network create hotelio-net
docker compose down --remove-orphans
gradle clean build
docker compose up -d --build