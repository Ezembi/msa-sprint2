# Task 5: Настройка управления трафиком с Istio

## Описание решения

Для сервиса `booking-service` настроен Istio Service Mesh с поддержкой:
- **Канареечного релиза** - 90% трафика на v1, 10% на v2
- **Fallback-маршрутизации** - при сбое v1 трафик перенаправляется на v2 (через Retry + OutlierDetection)
- **Circuit Breaking** - ограничение соединений и автоматическое исключение нездоровых подов
- **Feature Flags** - маршрутизация на v2 по заголовку `X-Feature-Enabled: true` через EnvoyFilter + VirtualService

## Описание конфигурационных файлов

### values-v1.yaml
- Основная версия сервиса
- `createService: true` - создаёт Kubernetes Service
- `ENABLE_FEATURE_X: false` - endpoint `/feature` отключен
- `image.tag: v1`

### values-v2.yaml
- Канареечная версия с feature flag
- `createService: false` - Service уже создан через v1
- `ENABLE_FEATURE_X: true` - endpoint `/feature` включен
- `image.tag: v2`

### virtual-service.yaml
- **Gateway** - принимает входящий HTTP-трафик на порт 80
- **VirtualService** - canary-маршрут: 90% на v1, 10% на v2. Retry (3 попытки, timeout 2s) при ошибках 5xx, gateway-error, connect-failure, refused-stream

### destination-rule.yaml
- **Subsets** - v1 и v2, определённые по label `version`
- **ConnectionPool** - ограничение: 50 pending HTTP/1.1 запросов, 100 HTTP/2 запросов (Circuit Breaker)
- **OutlierDetection** - исключение хоста из пула после 1 ошибки 5xx с интервалом проверки 1s на 30 секунд. `maxEjectionPercent: 100` позволяет исключить все нездоровые хосты (обеспечивает fallback)

### envoy-filter.yaml
- Применяется к Ingress Gateway (`istio: ingressgateway`) в namespace `istio-system`
- Добавляет HTTP_ROUTE правило: при заголовке `x-feature-enabled: true` трафик идёт на cluster v2
- Работает на уровне Envoy route configuration, без Lua-скриптов

## Процесс раскатки
### 1. Запуск Minikube
```bash
minikube start --driver=docker
```

### 2. Запуск istio в minikube
```bash
# Устанавливаем Istio с профилем demo
istioctl install --set profile=demo -y

# Включаем автоматическую sidecar-инъекцию Envoy в namespace default
kubectl label namespace default istio-injection=enabled --overwrite
```

### 3. Сборка Docker-образов для v1 и v2
Код сервиса одинаковый для обеих версий - поведение определяется переменными окружения `SERVICE_VERSION` и `ENABLE_FEATURE_X`.
```bash
cd tasks/task5/booking-service
minikube image build -t booking-service:v1 .
minikube image build -t booking-service:v2 .
```

### 4. Деплой двух версий сервиса через Helm
```bash
cd tasks/task5

# Деплой v1 - основная версия
helm upgrade --install booking-v1 ./helm/booking-service -f results/values-v1.yaml

# Деплой v2 - канареечная версия с фича-флагом
helm upgrade --install booking-v2 ./helm/booking-service -f results/values-v2.yaml
```

### 5. Проверка, что поды запущены с sidecar
```bash
kubectl get pods -l app=booking-service
```
Ожидаем, что у каждого пода будет 2/2 контейнера

### 6. Применение Istio-ресурсов
```bash
cd tasks/task5/results

# VirtualService - канареечный релиз (90/10)
kubectl apply -f virtual-service.yaml

# DestinationRule - subsets v1/v2
kubectl apply -f destination-rule.yaml

# EnvoyFilter - маршрутизация по заголовку X-Feature-Enabled
kubectl apply -f envoy-filter.yaml
```

### 7. Настройка доступа
```bash
kubectl port-forward -n istio-system svc/istio-ingressgateway 9090:80 &
```
