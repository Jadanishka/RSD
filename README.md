# Board Games Store — практична 2.3

Java 21, Spring Boot 3.4.13, PostgreSQL 16, Liquibase, JPA, Testcontainers.

## Запуск (PowerShell)

```powershell
docker compose up -d
docker compose ps
.\mvnw.cmd clean test
.\mvnw.cmd spring-boot:run
```

Docker Desktop має працювати. Тести використовують окремий контейнер, а не базу docker compose. Liquibase створює 20 записів при першому запуску. Старі CRUD-методи збережено; нові методи додають пагінацію, VIEW та функцію. Приклади запитів у requests.md.

## Архітектура

Controller → Service → BoardGameRepository → JpaBoardGameRepositoryAdapter → BoardGameJpaRepository → PostgreSQL.

Профіль inmemory залишає старе сховище доступним. За замовчуванням використовується PostgreSQL. VIEW affordable_board_games містить ігри до 1000 включно; count_board_games_by_category повертає кількість за категорією.

## Перевірка

```powershell
.\mvnw.cmd test '-Djunit.jupiter.testmethod.order.default=org.junit.jupiter.api.MethodOrderer$Random'
```

## Git

Скопіюйте файли до існуючого проєкту, зберігши .git. Видаліть старий src/main/resources/application.properties, якщо залишився. Не видаляйте дані Docker без потреби.

```powershell
git status
git add .
git commit -m "Practical 2.3 - PostgreSQL, Liquibase and pagination"
git push
```
