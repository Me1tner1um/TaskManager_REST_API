# Task Management REST API

REST API для управления задачами с JWT-авторизацией, ролевой моделью и гибкой фильтрацией. Проект портфолио на Spring Boot.

## Tech Stack

| Технология | Версия | Назначение |
|---|---|---|
| Java | 17 | Основной язык |
| Spring Boot | 4.x | Фреймворк приложения |
| Spring Security | 7.x | Авторизация и аутентификация |
| Spring Data JPA | 4.x | ORM и работа с БД |
| PostgreSQL | 15 | Реляционная база данных |
| jjwt | 0.12.6 | Генерация и валидация JWT |
| Lombok | latest | Сокращение boilerplate |
| Docker Compose | latest | Локальный запуск окружения |

## Getting Started

Единственное требование — установленный [Docker Desktop](https://www.docker.com/products/docker-desktop/).

```bash
docker compose up --build
```

Приложение будет доступно на `http://localhost:8080`

Первая сборка займёт 2-3 минуты — Maven скачает зависимости внутрь образа.

## API Documentation

Swagger UI: [http://localhost:8080/swagger-ui/index.html](http://localhost:8080/swagger-ui/index.html)

## API Endpoints

### Аутентификация

| Метод | URL | Описание | Доступ |
|---|---|---|---|
| POST | /api/auth/register | Регистрация нового пользователя | Public |
| POST | /api/auth/login | Вход, получение токенов | Public |
| POST | /api/auth/refresh | Обновление access токена | Public |

### Задачи

| Метод | URL | Описание | Доступ |
|---|---|---|---|
| GET | /api/tasks | Список задач (фильтры, пагинация) | User |
| POST | /api/tasks | Создать задачу | User |
| GET | /api/tasks/{id} | Получить задачу по ID | User |
| PUT | /api/tasks/{id} | Полное обновление задачи | User |
| PATCH | /api/tasks/{id}/status | Изменить статус задачи | User |
| PATCH | /api/tasks/{id}/assign | Назначить исполнителя | User |
| DELETE | /api/tasks/{id} | Удалить задачу | Admin |

### Пользователи

| Метод | URL | Описание | Доступ |
|---|---|---|---|
| GET | /api/users/me | Мой профиль | User |
| GET | /api/users | Список всех пользователей | Admin |
| PUT | /api/users/{id}/role | Изменить роль пользователя | Admin |

### Фильтрация и пагинация задач

```
GET /api/tasks?status=TODO&priority=HIGH&assigneeId={uuid}&page=0&size=10&sort=createdAt,desc
```

Доступные значения `status`: `TODO`, `IN_PROGRESS`, `DONE`, `CANCELLED`

Доступные значения `priority`: `LOW`, `MEDIUM`, `HIGH`, `CRITICAL`

## Авторизация

API использует JWT Bearer токены.

1. Зарегистрируйтесь или войдите через `/api/auth/register` или `/api/auth/login`
2. Скопируйте `accessToken` из ответа
3. Передавайте токен в заголовке каждого запроса:

```
Authorization: Bearer <ваш_токен>
```

Access токен живёт **15 минут**. Для обновления используйте `/api/auth/refresh` с `refreshToken` (живёт 7 дней).

## Жизненный цикл задачи

```
TODO ──→ IN_PROGRESS ──→ DONE
  │            │
  └────────────┴──→ CANCELLED
```

Недопустимые переходы статусов возвращают `HTTP 400`.

## Архитектура

```
HTTP Request
     │
     ▼
JwtAuthFilter (проверка токена)
     │
     ▼
Controller (валидация входных данных)
     │
     ▼
Service (бизнес-логика)
     │
     ▼
Repository (Spring Data JPA)
     │
     ▼
PostgreSQL
```

## Структура проекта

```
src/main/java/com/Me1tner1um/taskapi/
├── config/          # SecurityConfig, SwaggerConfig
├── controller/      # AuthController, TaskController, UserController
├── dto/
│   ├── request/     # RegisterRequest, LoginRequest, TaskRequest...
│   └── response/    # AuthResponse, TaskResponse, UserResponse...
├── exception/       # GlobalExceptionHandler, кастомные исключения
├── model/           # User, Task, Role, TaskStatus, TaskPriority
├── repository/      # UserRepository, TaskRepository
├── security/        # JwtService, JwtAuthFilter, UserDetailsServiceImpl
└── service/         # AuthService, TaskService, UserService
```