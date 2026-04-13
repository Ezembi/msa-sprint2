# Используем официальный минимальный образ Go
FROM golang:1.21-alpine

# Ожидаемый код:
RUN apk add --no-cache curl

# Устанавливаем рабочую директорию
WORKDIR /app

# Копируем Go-файл
COPY main.go .

# Ожидаемый код:
RUN go build -o booking-service main.go

# Ожидаемый код:
CMD ["./booking-service"]
