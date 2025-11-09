# Learning Platform - Учебная платформа

Веб-приложение учебной платформы на базе Spring Boot с использованием Hibernate/JPA для работы с базой данных PostgreSQL.

## Описание проекта

Приложение реализует полнофункциональную учебную платформу со следующими возможностями:
- Управление курсами, модулями и уроками
- Регистрация студентов на курсы
- Выдача и проверка домашних заданий
- Проведение тестов и викторин
- Система отзывов о курсах
- Управление пользователями (студенты, преподаватели, администраторы)

## Технологический стек

- **Java 17+**
- **Spring Boot 3.2.0**
- **Spring Data JPA**
- **Hibernate (JPA)**
- **PostgreSQL**
- **Maven**
- **Lombok**

## Структура базы данных

Проект содержит 15 сущностей JPA:

1. **User** - Пользователи системы (студенты, преподаватели, администраторы)
2. **Profile** - Профили пользователей (биография, аватар, контакты)
3. **Category** - Категории курсов
4. **Course** - Учебные курсы
5. **Enrollment** - Записи студентов на курсы
6. **Module** - Модули курса
7. **Lesson** - Уроки в модулях
8. **Assignment** - Домашние задания
9. **Submission** - Решения заданий от студентов
10. **Quiz** - Тесты/викторины
11. **Question** - Вопросы теста
12. **AnswerOption** - Варианты ответов
13. **QuizSubmission** - Результаты прохождения тестов
14. **CourseReview** - Отзывы о курсах
15. **Tag** - Теги для курсов

### Типы связей

- **One-to-One**: User ↔ Profile, Module ↔ Quiz
- **One-to-Many**: Course → Module, Module → Lesson, Lesson → Assignment, Assignment → Submission
- **Many-to-Many**: Course ↔ Tag (через промежуточную таблицу), Course ↔ User (через Enrollment)

Все связи настроены с **ленивой загрузкой (LAZY)** по умолчанию для коллекций.

## Требования

- Java 17 или выше
- Maven 3.6+
- PostgreSQL 12+ (или Docker для запуска PostgreSQL)

## Установка и настройка

### 1. Клонирование репозитория

```bash
git clone https://github.com/rubtsov-oleg/orm
cd orm
```

### 2. Настройка базы данных PostgreSQL

Создайте базу данных:

```sql
CREATE DATABASE learning_platform;
```

### 3. Настройка конфигурации

Параметры подключения к базе данных настраиваются через переменные окружения.

**Вариант 1: Использование .env файла (рекомендуется)**

Создайте файл `.env` в корне проекта на основе `.env.example`:

```bash
cp .env.example .env
```

Отредактируйте `.env` файл и укажите свои значения:

```properties
DB_URL=jdbc:postgresql://localhost:5433/learning_platform
DB_USERNAME=your_username
DB_PASSWORD=your_password
SPRING_PROFILES_ACTIVE=dev
SERVER_PORT=8080
```

**Вариант 2: Переменные окружения системы**

```bash
export DB_URL=jdbc:postgresql://localhost:5433/learning_platform
export DB_USERNAME=your_username
export DB_PASSWORD=your_password
export SPRING_PROFILES_ACTIVE=dev
export SERVER_PORT=8080
```

### 4. Сборка проекта

```bash
mvn clean install
```

### 5. Запуск приложения

```bash
mvn spring-boot:run
```

Приложение будет доступно по адресу: `http://localhost:8080`

## Запуск с Docker

Для быстрого запуска приложения с базой данных используйте Docker Compose:

### 1. Настройка переменных окружения

Создайте файл `.env` в корне проекта:

```bash
cp .env.example .env
```

Отредактируйте `.env` файл и укажите свои значения для продакшена:

```properties
POSTGRES_DB=learning_platform
POSTGRES_USER=postgres
POSTGRES_PASSWORD=your_secure_password
SPRING_PROFILES_ACTIVE=prod
SERVER_PORT=8080
```

### 2. Запуск приложения

```bash
docker-compose up -d
```

Приложение будет доступно по адресу: `http://localhost:8080` (или порт, указанный в `.env`)

### 3. Остановка

```bash
docker-compose down
```

Для удаления всех данных (включая базу данных):

```bash
docker-compose down -v
```

## API Endpoints

### Курсы

- `POST /api/courses` - Создать курс
- `GET /api/courses` - Получить все курсы
- `GET /api/courses/{id}` - Получить курс по ID
- `GET /api/courses/{id}/with-modules` - Получить курс с модулями (с JOIN FETCH)
- `PUT /api/courses/{id}` - Обновить курс
- `DELETE /api/courses/{id}` - Удалить курс
- `POST /api/courses/{id}/modules` - Добавить модуль к курсу
- `POST /api/courses/{id}/tags` - Добавить тег к курсу

### Записи на курсы

- `POST /api/enrollments` - Записать студента на курс
- `DELETE /api/enrollments/courses/{courseId}/students/{studentId}` - Отписать студента
- `GET /api/enrollments/students/{studentId}` - Получить записи студента
- `GET /api/enrollments/courses/{courseId}` - Получить записи на курс
- `PUT /api/enrollments/{id}/status` - Обновить статус записи

### Задания

- `POST /api/assignments` - Создать задание
- `POST /api/assignments/{id}/submit` - Отправить решение
- `PUT /api/assignments/submissions/{id}/grade` - Оценить решение
- `GET /api/assignments/{id}/submissions` - Получить решения по заданию
- `GET /api/assignments/students/{studentId}` - Получить решения студента

### Тесты

- `POST /api/quizzes` - Создать тест
- `POST /api/quizzes/{id}/questions` - Добавить вопрос
- `POST /api/quizzes/questions/{id}/options` - Добавить вариант ответа
- `POST /api/quizzes/{id}/submit` - Пройти тест
- `GET /api/quizzes/{id}` - Получить тест
- `GET /api/quizzes/students/{studentId}/submissions` - Получить результаты студента

### Пользователи

- `POST /api/users` - Создать пользователя
- `GET /api/users` - Получить всех пользователей
- `GET /api/users/{id}` - Получить пользователя по ID
- `POST /api/users/{id}/profile` - Создать профиль пользователя

### Отзывы о курсах

- `POST /api/reviews` - Создать отзыв о курсе
- `GET /api/reviews/courses/{courseId}` - Получить отзывы по курсу
- `GET /api/reviews/students/{studentId}` - Получить отзывы студента

## Примеры использования API

### Создание курса

```bash
curl -X POST http://localhost:8080/api/courses \
  -H "Content-Type: application/json" \
  -d '{
    "title": "Java Basics",
    "description": "Introduction to Java programming",
    "teacherId": 1,
    "categoryId": 1
  }'
```

### Запись студента на курс

```bash
curl -X POST http://localhost:8080/api/enrollments \
  -H "Content-Type: application/json" \
  -d '{
    "courseId": 1,
    "studentId": 2
  }'
```

### Отправка решения задания

```bash
curl -X POST http://localhost:8080/api/assignments/1/submit \
  -H "Content-Type: application/json" \
  -d '{
    "studentId": 2,
    "content": "My solution to the assignment",
    "filePath": "/path/to/file"
  }'
```

## CI/CD

Проект использует GitHub Actions для автоматизации сборки, тестирования и деплоя.

### Workflow файлы

- **`.github/workflows/ci.yml`** - Основной CI/CD pipeline:
  - Запускается при push и pull request в ветки `main`, `master`, `develop`
  - Выполняет сборку проекта с Java 17
  - Запускает все тесты с PostgreSQL (через GitHub Actions services)
  - Проверяет качество кода
  - Загружает артефакты (JAR файлы и результаты тестов)

- **`.github/workflows/release.yml`** - Сборка релизов:
  - Запускается при создании release или вручную через workflow_dispatch
  - Создает релизные артефакты (JAR, docker-compose.yml, Dockerfile, README.md)
  - Загружает их в GitHub Releases

## Тестирование

### Запуск интеграционных тестов

```bash
mvn test
```

Тесты используют H2 in-memory базу данных и проверяют:
- CRUD операции для всех основных сущностей
- Каскадное удаление связанных объектов
- Работу ленивой загрузки
- Бизнес-логику (запись на курс, отправка решений, прохождение тестов)

### Основные тесты

- `CourseIntegrationTest` - Тестирование создания курсов, модулей, уроков
- `EnrollmentIntegrationTest` - Тестирование записи студентов на курсы
- `AssignmentIntegrationTest` - Тестирование заданий и решений
- `QuizIntegrationTest` - Тестирование тестов и викторин
- `LazyLoadingTest` - Тестирование ленивой загрузки

## Валидация и обработка ошибок

Приложение использует Jakarta Bean Validation для валидации входных данных:
- Все DTO классы содержат аннотации валидации (@NotNull, @NotBlank, @Email, @Min, @Max)
- Контроллеры используют @Valid для автоматической валидации
- Централизованная обработка ошибок через @ControllerAdvice
- Корректные HTTP коды ответов (400 для валидации, 404 для не найденных ресурсов)

## API Документация (Swagger)

Приложение использует SpringDoc OpenAPI (Swagger) для интерактивной документации REST API.

### Доступ к документации:

После запуска приложения документация доступна по следующим адресам:

- **Swagger UI**: http://localhost:8080/swagger-ui.html
- **OpenAPI JSON**: http://localhost:8080/api-docs
- **OpenAPI YAML**: http://localhost:8080/api-docs.yaml

### Возможности:

- Интерактивное тестирование всех API endpoints
- Автоматическая генерация документации из аннотаций
- Описание всех параметров запросов и ответов
- Примеры запросов и ответов
- Группировка endpoints по тегам (Courses, Users, Enrollments, Assignments, Quizzes, Reviews)

### Конфигурация:

- Конфигурация Swagger находится в `OpenApiConfig.java`
- Все контроллеры документированы с помощью аннотаций `@Operation`, `@ApiResponse`, `@Tag`
- Настроены два сервера: Development (localhost:8080) и Production

## Логирование

Приложение использует SLF4J с Logback для полного логирования всех операций:

### Уровни логирования:
- **INFO**: Важные события (создание, обновление, удаление сущностей, запуск приложения)
- **DEBUG**: Детальная информация о выполнении операций (запросы, получение данных)
- **WARN**: Предупреждения (валидация, дублирование, некорректные данные)
- **ERROR**: Ошибки (не найденные ресурсы, исключения)

### Конфигурация логирования:
- Файл конфигурации: `src/main/resources/logback-spring.xml`
- Логи выводятся в консоль и в файл `learning-platform.log`
- Ротация логов: файлы сохраняются по дням, максимальный размер файла - 10MB, хранится 30 дней
- Разные уровни логирования для разных профилей:
  - **dev**: DEBUG для приложения, DEBUG для Spring Web
  - **prod**: INFO для приложения, WARN для Spring Web
  - **test**: WARN для всех компонентов

### Что логируется:
- Все операции CRUD в сервисах (создание, чтение, обновление, удаление)
- Все HTTP запросы в контроллерах (метод, путь, параметры)
- Ошибки валидации и исключения
- Инициализация данных при старте приложения
- SQL запросы Hibernate (в режиме DEBUG)

## Особенности реализации

### Ленивая загрузка (Lazy Loading)

Все связи типа `@OneToMany` и `@ManyToMany` настроены с `fetch = FetchType.LAZY`. Это означает:
- Коллекции не загружаются автоматически при загрузке родительской сущности
- При попытке доступа к коллекции вне транзакции может возникнуть `LazyInitializationException`
- Для загрузки связанных данных используются методы с `JOIN FETCH` в репозиториях

#### Обработка ленивой загрузки в REST API

Все ленивые коллекции и связи помечены аннотацией `@JsonIgnore` для предотвращения `LazyInitializationException` при сериализации JSON в REST API. Это стандартный подход для работы с ленивой загрузкой в веб-приложениях.

**Принципы обработки:**
- Базовые методы API (например, `GET /api/courses/{id}`) возвращают только основные поля сущности без связанных коллекций
- Для получения данных со связанными сущностями используются специальные методы с `JOIN FETCH`:
  - `GET /api/courses/{id}/with-modules` - возвращает курс с модулями (использует `JOIN FETCH` для загрузки модулей)
- Все ленивые связи (`@ManyToOne`, `@OneToOne`, `@OneToMany`, `@ManyToMany`) помечены `@JsonIgnore` для предотвращения циклических ссылок и ошибок сериализации

**Демонстрация проблемы ленивой загрузки:**
См. интеграционный тест `LazyLoadingTest.java`, который демонстрирует:
- Корректную работу ленивой загрузки внутри транзакции
- Использование `JOIN FETCH` для явной загрузки связанных данных
- Проблемы, возникающие при попытке доступа к ленивым коллекциям вне транзакции

### Каскадные операции

Настроены каскадные операции для:
- Удаление курса → удаление модулей и уроков
- Удаление модуля → удаление уроков
- Удаление урока → удаление заданий
- Удаление задания → удаление решений

### Уникальные ограничения

- Email пользователя должен быть уникальным
- Студент может быть записан на курс только один раз
- Студент может отправить только одно решение на задание

## Структура проекта

```
src/
├── main/
│   ├── java/com/skillfactory/platform/
│   │   ├── entity/
│   │   ├── repository/
│   │   ├── service/
│   │   ├── controller/
│   │   └── LearningPlatformApplication.java
│   └── resources/
│       └── application.properties
└── test/
    ├── java/com/skillfactory/platform/integration/
    │   └── *Test.java
    └── resources/
        └── application-test.properties
```
