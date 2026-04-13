# Отчёт по выполнению задания 3 - Apollo Federation (GraphQL Gateway)

## Цель задания

Реализовать федеративный GraphQL-шлюз на базе Apollo Federation, который объединяет три подграфа:
- **booking-subgraph** - данные о бронированиях с ACL-контролем по заголовку `x-user-id`
- **hotel-subgraph** - данные об отелях, получаемые через REST от монолита
- **promocode-subgraph** - логика промокодов и расчёта скидок

## Внесённые изменения
### 1. `gateway/index.js` - передача заголовка аутентификации в подграфы
Добавлен класс `AuthDataSource`, расширяющий `RemoteGraphQLDataSource`. Он перехватывает каждый запрос к подграфу и проставляет заголовок `x-user-id` из контекста шлюза.

### 2. `booking-subgraph/index.js` - реализация резолверов с ACL
Реализованы:
- **`bookingsByUser`** - возвращает бронирования по userId. Проверяет, что заголовок `x-user-id` совпадает с запрашиваемым userId; иначе бросает ошибку `Forbidden: access denied`.
- **`__resolveReference`** - резолвер федеративной ссылки на сущность `Booking`. Аналогичная ACL-проверка.

### 3. `hotel-subgraph/index.js` - интеграция с монолитом через DataLoader
Добавлена зависимость `dataloader`. Реализован `createHotelLoader` - DataLoader, который загружает данные об отелях из монолита по REST (`GET /api/hotels/:id`). DataLoader автоматически батчирует запросы в рамках одного GraphQL-запроса, предотвращая N+1.

### 4. `promocode-subgraph/` - новый подграф (создан с нуля)
Новый сервис на порту 4003, отвечающий за логику промокодов.

Резолверы используют `MOCKS`-справочник промокодов (3 тестовых кода: `TESTCODE1`–`TESTCODE3`). При отсутствии промокода возвращается информация о невалидном коде.

### 5. `docker-compose.yml` - расширение инфраструктуры
Добавлены сервисы:
- **`hotelio-monolith`** - Spring Boot-монолит (порт 8080), подключённый к `monolith-db`.
- **`monolith-db`** - PostgreSQL 15 (порт 5432) с именованным volume `monolith-db-data`.
- **`promocode-subgraph`** - новый подграф (порт 4003).

Все сервисы переведены в общую сеть `hotelio-net`.

## Результаты проверки

### Запущенные контейнеры (`docker ps`)
```
CONTAINER ID   IMAGE                      PORTS                    NAMES
218f035ed861   task3-apollo-gateway       0.0.0.0:4000->4000/tcp   task3-apollo-gateway-1
c2c9cc259120   task3-hotel-subgraph       0.0.0.0:4002->4002/tcp   task3-hotel-subgraph-1
98063131a2f7   task3-booking-subgraph     0.0.0.0:4001->4001/tcp   task3-booking-subgraph-1
516f93d1a0ed   task3-hotelio-monolith     0.0.0.0:8080->8080/tcp   hotelio-monolith
73c18d74b771   postgres:15                0.0.0.0:5432->5432/tcp   hotelio-db
155ad01e36a3   task3-promocode-subgraph   0.0.0.0:4003->4003/tcp   task3-promocode-subgraph-1
```

### Успешный запрос (с заголовком `x-user-id: test-user-1`)
```graphql
query {
  bookingsByUser(userId: "test-user-1") {
    id userId hotelId promoCode
    discountPercent
    discountInfo { isValid discount description }
    hotel { id city rating description operational fullyBooked }
  }
}
```

Ответ содержит 2 бронирования с полными данными об отелях из монолита и рассчитанными скидками (10% и 20%). Полный ответ - в файле `success_response.txt`.

### Запрос без авторизации (без заголовка `x-user-id`)

Возвращается ошибка `Forbidden: access denied` от `booking-subgraph`. Полный ответ - в файле `error_response.txt`.
