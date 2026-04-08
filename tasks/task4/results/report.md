# Отчёт по заданию 4: CI/CD + Helm + Service Discovery

## Что было реализовано

### 1. Docker-образ (booking-service/Dockerfile)

- Базовый образ: `golang:1.21-alpine`
- Устанавливается `curl` (для health-check и отладки внутри контейнера)
- Копируется `main.go`
- Компилируется бинарник `booking-service` из `main.go`
- Сервис открывает порт `8080`, отвечает на `/ping` -> `pong`
- При `ENABLE_FEATURE_X=true` появляется дополнительный эндпоинт `/feature`

### 2. Helm-чарт (helm/booking-service/)

Доработаны шаблоны и values:

**deployment.yaml:**
- Добавлены `livenessProbe` и `readinessProbe` по `/ping`
- `imagePullPolicy` вынесен в `values.yaml`
- Добавлены `env[]` — переменные окружения из values
- Добавлены `resources`

**values.yaml (базовый):**
- `replicaCount: 1`
- `image.pullPolicy: Never` — необходим для локального образа в minikube
- `env: [{ENABLE_FEATURE_X: "false"}]`
- `resources.requests`: cpu 100m, memory 64Mi
- `resources.limits`: cpu 200m, memory 128Mi
- `livenessProbe` / `readinessProbe` по `/ping` на порту 8080

### 3. Варианты values

| Параметр         | staging | prod  |
|------------------|---------|-------|
| replicaCount     | 1       | 2     |
| ENABLE_FEATURE_X | true    | false |
| cpu request      | 100m    | 200m  |
| memory request   | 64Mi    | 128Mi |
| cpu limit        | 200m    | 500m  |
| memory limit     | 128Mi   | 256Mi |

### 4. CI/CD пайплайн (.gitlab-ci.yml)

Стадии:
- **build** — `docker build -t booking-service:latest ./booking-service`
- **test** — запуск контейнера, `curl /ping`, остановка контейнера
- **deploy** — `minikube image load` + `helm upgrade --install`
- **tag** — создание git-тега с timestamp (`v20260408123456`)

### 5. Service Discovery (DNS)

Kubernetes автоматически регистрирует DNS-имя для каждого сервиса. `booking-service` в namespace `default` доступен изнутри кластера.

## Команды для деплоя

```bash
# Сборка образа
docker build -t booking-service:latest ./booking-service

# Запуск Minikube
minikube start --driver=docker 

# Загрузка в minikube
minikube image load booking-service:latest

# Деплой (staging)
helm upgrade --install booking-service ./helm/booking-service -f results/values-staging.yaml

# Деплой (prod)
helm upgrade --install booking-service ./helm/booking-service -f results/values-prod.yaml

# Доступ снаружи
kubectl port-forward svc/booking-service 8080:80

# Проверка
./check-status.sh

# Проверка DNS внутри кластера
./check-dns.sh

# Проверка 
curl http://localhost:8080/ping

```

## Пример вывода check-status.sh

```
▶️ Checking booking-service deployment...
NAME                              READY   STATUS    RESTARTS   AGE
booking-service-78d99d7dd5-abc    1/1     Running   0          1m

▶️ Checking service...
NAME              TYPE        CLUSTER-IP      PORT(S)   AGE
booking-service   ClusterIP   10.96.170.171   80/TCP    1m
```

## Пример вывода check-dns.sh

```
▶️ Running in-cluster DNS test...
pong
✅ Success
```
