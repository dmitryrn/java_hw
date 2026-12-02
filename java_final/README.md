# Media Portal CMS

Бэкенд мультиформатного медиапортала на Spring Boot.

## Технологии

- Java 21 и Spring Boot 4.0.8
- PostgreSQL для хранения контента и пользователей
- Redis для кеширования, счётчиков просмотров и рейтинга популярности
- Spring Security с аутентификацией через JWT
- Документация Swagger/OpenAPI

## Запуск баз данных

Для запуска PostgreSQL и Redis необходим Docker:

```bash
docker compose up -d
```

## Запуск приложения

```bash
./mvnw spring-boot:run
```

Запуск всех тестов (для интеграционных тестов с PostgreSQL требуется работающий Docker):

```bash
./mvnw test
```

Запуск только интеграционных тестов регистрации:

```bash
./mvnw -Dtest=RegistrationIntegrationTest test
```

Testcontainers запускает временный контейнер PostgreSQL. Тесты отправляют запросы
на настоящий HTTP-сервер и очищают таблицу пользователей до и после каждого
сценария. Для регистрации Redis не требуется.

## Документация

Swagger UI:

```text
http://localhost:8080/swagger-ui.html
```

OpenAPI JSON:

```text
http://localhost:8080/v3/api-docs
```

## Маршруты аутентификации

### Регистрация

```http
POST /api/auth/register
Content-Type: application/json
```

```json
{
  "username": "editor",
  "password": "password123"
}
```

Ответ имеет статус `201 Created` и содержит ID и имя нового пользователя:

```json
{
  "id": "7c7a5b12-7cbe-4a02-9c4d-65c0d3076a3e",
  "username": "editor"
}
```

### Вход

```http
POST /api/auth/login
Content-Type: application/json
```

```json
{
  "username": "editor",
  "password": "password123"
}
```

Используйте полученный токен для запросов на управление контентом:

```text
Authorization: Bearer <token>
```

## Маршруты для работы с контентом

| Метод | Маршрут | Доступ |
|---|---|---|
| `POST` | `/api/content` | С аутентификацией |
| `GET` | `/api/content` | Публичный |
| `GET` | `/api/content/{id}` | Публичный |
| `PUT` | `/api/content/{id}` | С аутентификацией |
| `DELETE` | `/api/content/{id}` | С аутентификацией |
| `POST` | `/api/content/{id}/views` | Публичный |
| `GET` | `/api/content/popular` | Публичный |

Фильтрация списка по типу:

```text
GET /api/content?type=ARTICLE
GET /api/content?type=VIDEO
GET /api/content?type=PODCAST
```

### Статья

```json
{
  "type": "ARTICLE",
  "title": "Введение в Spring Boot",
  "text": "Текст статьи",
  "author": "Иван Иванов",
  "publicationDate": "2026-10-20"
}
```

### Видео

```json
{
  "type": "VIDEO",
  "title": "Урок по Spring Boot",
  "url": "https://example.com/video",
  "durationSeconds": 1200
}
```

### Подкаст

```json
{
  "type": "PODCAST",
  "title": "Подкаст о Java",
  "audioUrl": "https://example.com/podcast.mp3",
  "episodes": [
    {
      "number": 1,
      "title": "Введение",
      "durationSeconds": 1800
    }
  ]
}
```

`POST /api/content/{id}/views` увеличивает общий счётчик просмотров и обновляет
рейтинг текущего часа в Redis Sorted Set. `GET /api/content/popular` возвращает
наиболее просматриваемый контент за текущий час по UTC.
