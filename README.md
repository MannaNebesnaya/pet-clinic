# semantic-coverage-demo

Демо-репозиторий для тестового задания в Reksoft — «semantic coverage», системы сопоставления
бизнес-требований и автотестов (карта «требование → тесты», coverage score, evidence).

Основа — [spring-petclinic](https://github.com/spring-projects/spring-petclinic)
(commit `6b2ad3e`, лицензия Apache 2.0, см. [LICENSE.txt](LICENSE.txt) и
[docs/upstream-readme.md](docs/upstream-readme.md)). Поверх базы дописаны:

- **сценарии требований** — `docs/requirements/REQ-*.md`: user story + acceptance
  criteria (happy / edge / negative);
- **тесты, трассируемые на требования** — помечены `@Tag("REQ-N")`;
- **код**, закрывающий недостающие acceptance criteria.

## Структура

| Путь | Назначение |
|---|---|
| `docs/requirements/` | сценарии REQ-1..REQ-5 (user story + AC) |
| `src/main/java/.../owner/` | домен: владельцы, питомцы, визиты |
| `src/checkstyle/checkstyle.xml` | Java-ruleset (correctness-чеки) |

## Сборка и проверки

```bash
./mvnw validate   # spring-javaformat + nohttp + checkstyle
./mvnw test       # юнит- и интеграционные тесты (H2; MySql/Postgres через Testcontainers)
./mvnw spring-boot:run   # запуск приложения, http://localhost:8080
```

Интеграционные тесты MySql/Postgres требуют запущенного Docker (Testcontainers).

## CI

GitHub Actions (`.github/workflows/ci.yml`), срабатывает на push в `main` и на PR:

- **Checkstyle & format** — `mvnw validate`: форматирование Spring, nohttp, checkstyle;
- **Tests** — `mvnw test`: полная батарея тестов.

Ветка сливается в `main` только при зелёных чеках.
