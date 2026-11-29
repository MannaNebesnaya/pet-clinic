# REQ-2: поиск владельца по фамилии

**User Story.** Как сотрудник клиники, я хочу искать владельцев по фамилии,
чтобы быстро находить нужную карточку клиента.

**Строгий уровень:** witness-точки happy/edge/negative с честными процентами
покрытия (кандидат на демонстрацию semantic coverage).

## Acceptance Criteria

- **AC-2.1 (happy)** — поиск по точной фамилии находит владельца.
- **AC-2.2 (happy)** — поиск по началу фамилии (частичное совпадение) возвращает
  всех владельцев, чья фамилия начинается с запроса.
- **AC-2.3 (edge)** — регистр запроса не влияет на результат: `davis` находит
  тех же, что и `Davis`. Регистронезависимость гарантируется запросом
  (`lower(...) LIKE lower(...)`), а не коллацией конкретной СУБД.
- **AC-2.4 (edge)** — пробелы вокруг запроса игнорируются (`" Franklin "` →
  `Franklin`).
- **AC-2.5 (negative)** — при отсутствии совпадений возвращается форма поиска с
  сообщением «not found», без списка.
- **AC-2.6 (edge)** — пустой запрос возвращает всех владельцев (первая страница
  списка).

## Traceability

| AC | Тесты |
|---|---|
| AC-2.1 | `ClinicServiceTests.shouldFindOwnersByLastName` |
| AC-2.2 | `OwnerSearchRequirementsTests.shouldFindOwnersByLastNamePrefix` (`@Tag("REQ-2")`) |
| AC-2.3 | `OwnerSearchRequirementsTests.shouldFindOwnersRegardlessOfLastNameCase` (`@Tag("REQ-2")`) |
| AC-2.4 | `OwnerControllerTests.processFindFormIgnoresSurroundingWhitespace` |
| AC-2.5 | `OwnerControllerTests.processFindFormNoOwnersFound` |
| AC-2.6 | `OwnerControllerTests.processFindFormWithWhitespaceOnlyLastNameReturnsAllOwners` |
