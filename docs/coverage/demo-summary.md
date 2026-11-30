# Demo Summary: semantic coverage REQ-1..5

Полный разбор — `docs/coverage/coverage-report.md` (методика, evidence-цитаты, вердикты
по каждому AC).

## Результат по покрытию

| REQ | Покрыто | Score | Вердикт |
|---|---|---|---|
| REQ-1 CRUD владельца | 4/4 AC | 100% | Covered |
| REQ-2 поиск по фамилии | 6/6 AC | 100% | Covered |
| REQ-3 карточка владельца | 1/3 AC | 33% | Partially |
| REQ-4 визит питомцу | 3/3 AC | 100% | Covered |
| REQ-5 валидация формы | 4/4 AC | 100% | Covered |
| **Итого** | **18/20 AC** | **90%** | |

Сьют: 89 тест-методов, 92 выполнения (параметризованный тест телефона разворачивается
в 4 прогона), полный прогон зелёный. Witness-тесты с `@Tag("REQ-2"/"REQ-4"/"REQ-5")`
дают детерминированный сигнал E3; покрытие upstream-тестами без тегов — уровень E2.

## Разрывы (гэпы)

1. **AC-3.3** — карточка с несуществующим ID: `IllegalArgumentException` есть в коде
   (`OwnerController.java:182-183`), автотеста нет (задокументирован в REQ-3).
2. **AC-3.2** — владелец без питомцев: теста нет. Владелец id=7 (Jeff Black) без
   питомцев уже есть в сид-данных H2 — тест пишется без подготовки данных.
3. **AC-4.2** — прогон только с сегодняшней датой; прошедшая дата подтверждается той же
   веткой `VisitController.java:100-102`, но не прогоняется отдельно.
4. **Битая ссылка в REQ-3**: трассировка ссылается на несуществующий
   `OwnerRepositoryRequirementsTests`.

## Выводы для команды

- **Дописать:** 2 теста на REQ-3 (несуществующий ownerId; владелец без питомцев) —
  закрывают единственный жёлтый REQ. Дешёвое усиление: прошедшая дата в AC-4.2;
  HTTP-прогон unknown petId через `VisitController`.
- **Сиротские тесты** (вне всех трассировок, но семантически релевантные AC — включить
  в трассировки): `ClinicServiceTests.shouldInsertOwner` → AC-1.1,
  `ClinicServiceTests.shouldUpdateOwner` → AC-1.2,
  `OwnerSearchRequirementsTests.shouldReturnNoOwnersWhenNothingMatches` → AC-2.5,
  `OwnerVisitRequirementsTests.shouldAddVisitToOwnedPet` → AC-4.1,
  `ClinicServiceTests.shouldAddNewVisitForPet` → AC-4.1. Их включение поднимает
  корроборацию нескольких AC с E2 до E3 без написания нового кода.
- **Документировать:** обновить REQ-3 (битая ссылка, формулировка гэпа AC-3.2);
  остальные upstream-тесты (vets, pet types, пагинация поиска, GET-формы) лежат вне
  скоупа REQ-1..5 — либо завести для них требования, либо явно пометить как
  инфраструктурные.
