# REQ-3: карточка владельца

**User Story.** Как сотрудник клиники, я хочу открывать карточку владельца со
списком его питомцев и их визитов, чтобы видеть полную историю обращений клиента.

## Acceptance Criteria

- **AC-3.1 (happy)** — карточка владельца отображает персональные данные,
  питомцев и визиты каждого питомца.
- **AC-3.2 (edge)** — карточка владельца без питомцев открывается без ошибок.
- **AC-3.3 (negative)** — запрос карточки с несуществующим ID завершается
  ошибкой «Owner not found».

## Traceability

| AC | Тесты |
|---|---|
| AC-3.1 | `OwnerControllerTests.showOwner`, `ClinicServiceTests.shouldFindSingleOwnerWithPet` |
| AC-3.2 | `ClinicServiceTests.shouldFindSingleOwnerWithPet` (владелец без питомцев в данных отсутствует — гэп; см. `OwnerRepositoryRequirementsTests`) |
| AC-3.3 | поведение `OwnerController.showOwner` (`IllegalArgumentException`) — автотеста нет (гэп) |
