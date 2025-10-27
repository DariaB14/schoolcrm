# SchoolCRM

**SchoolCRM** - это система управления языковой школой на Spring Boot:
- Управление студентами, группами, уроками, родителями, преподавателями и платежами
- Безопасность на уровне ролей (teacher/manager)
- Документированный REST API ([Swagger UI](http://localhost:8080/swagger-ui.html))
- Встроенные миграции liquibase
- Тестовое покрытие: 70% с интеграционными + unit-тестами

## Особенности

- Spring Boot 3.x, Java 17
- PostgreSQL, миграции через Liquibase
- REST контроллеры REST с Swagger-документацией
- MapStruct мапперы, явный Enrichment для связанных данных
- Управление ролями пользователей (MANAGER и TEACHER), безопасный доступ к сущностям
- Гибкая обработка ошибок 

##  Установка и запуск

### Локальный запуск

1. Клонируйте репозиторий:
git clone https://github.com/DariaB14/schoolcrm.git
2. Запустите базу данных:
   docker run --name schoolcrm-db -d -e POSTGRES_DB=language_school -e POSTGRES_USER=postgres -e POSTGRES_PASSWORD=1234 -p 5433:5432 postgres:latest
3. Запустите приложение:
   mvn spring-boot:run

### Запуск в Docker

docker compose up -d

## API документация

После запуска приложения документация доступна по адресам:

Swagger UI: http://localhost:8080/swagger-ui.html
API Docs: http://localhost:8080/v3/api-docs
