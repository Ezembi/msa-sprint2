docker network create hotelio-net
docker compose down --remove-orphans
docker volume rm monolith-db-data
docker compose up -d --build
