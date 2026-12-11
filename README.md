# Информационно-справочная система клуба настольных игр

Курсовой проект по дисциплине "Современные технологии программирования".

Приложение предназначено для ведения каталога игр, расписания встреч и записей участников. Поддерживаются три роли: пользователь, организатор и администратор.

## Требования

- JDK 21, Maven 3.9 или IntelliJ IDEA со встроенным Maven.
- PostgreSQL 16 либо Docker Desktop.

## Запуск

В каталоге проекта:

```bash
docker compose up -d
docker compose ps
```

Сервис `db` должен перейти в состояние `healthy`. При использовании установленного PostgreSQL вместо Docker база создаётся командами из `scripts/setup-local.sql` (от имени администратора, по одной команде). Оба варианта одновременно на порту 5432 не запускаются.

Для запуска через Maven в PowerShell:

```powershell
$env:DB_PASSWORD = 'bg123'
$env:CLUB_DEMO = 'true'
mvn spring-boot:run
```

В IntelliJ IDEA используется конфигурация Application, JDK 21, главный класс `ru.fa.boardclub.BoardClubApplication`, рабочий каталог проекта и переменные окружения `DB_PASSWORD=bg123;CLUB_DEMO=true`.

Адрес приложения: http://localhost:8080.

## Настройки

| Параметр | Значение по умолчанию |
|---|---|
| `DB_URL` | `jdbc:postgresql://localhost:5432/boardclub` |
| `DB_USER` | `boardclub` |
| `DB_PASSWORD` | `bg123` |
| `CLUB_PORT` | `8080` |
| `CLUB_DEMO` | `false` |

При первом запуске с `CLUB_DEMO=true` пустая база заполняется демонстрационными данными. Для обычного режима первоначальный пароль администратора задаётся переменной `CLUB_ADMIN_PASSWORD`. Локальные демонстрационные пароли не предназначены для публичного сервера.

Данные страницы "Об авторе" находятся в `src/main/resources/templates/about.html`.

## Демонстрационные аккаунты

| Роль | Логин | Пароль |
|---|---|---|
| Администратор | `admin` | `AdminDemo2026!` |
| Организатор | `organizer` | `Organizer2026!` |
| Пользователь | `player` | `PlayerDemo2026!` |

## Тестирование и сборка

```bash
mvn clean test
mvn package
```

Тесты по умолчанию выполняются с отдельной базой H2. Отчёты Maven сохраняются в `target/surefire-reports`. Исполняемый JAR: `target/board-game-club-1.0.0.jar`.

## Структура проекта

- `src/main/java` - серверная часть.
- `src/main/resources` - настройки, миграции, шаблоны и статические ресурсы.
- `src/test` - интеграционные тесты.
- `docs/architecture.md` - архитектура и модель данных.
- `docs/verification.md` - сценарии проверки.

Схема базы обновляется Flyway при запуске. Данные PostgreSQL в Docker хранятся в томе `club_data`.
