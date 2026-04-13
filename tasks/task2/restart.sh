docker network create hotelio-net
docker compose down --remove-orphans
docker volume rm task2_booking-history-db-data
docker volume rm task2_booking-db-data
docker volume rm monolith-db-data
docker compose up -d --build
