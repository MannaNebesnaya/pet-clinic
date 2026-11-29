# REQ-4: добавление визита питомцу

**User Story.** Как сотрудник клиники, я хочу записывать визиты питомцу, чтобы
вести историю обращений по каждому животному.

## Acceptance Criteria

- **AC-4.1 (happy)** — визит с корректными данными (дата в будущем, непустое
  описание) сохраняется и привязывается к питомцу.
- **AC-4.2 (negative)** — визит с прошедшей или сегодняшней датой отклоняется:
  возврат на форму с ошибкой валидации.
- **AC-4.3 (negative)** — добавление визита питомцу с несуществующим ID
  завершается ошибкой «Invalid Pet identifier», визит не создаётся.

## Traceability

| AC | Тесты |
|---|---|
| AC-4.1 | `VisitControllerTests.processNewVisitFormSuccess` |
| AC-4.2 | `VisitControllerTests.processNewVisitFormHasErrorsWhenVisitDateIsNotInFuture` |
| AC-4.3 | `OwnerVisitRequirementsTests.shouldRejectVisitForUnknownPetId` (`@Tag("REQ-4")`) |
