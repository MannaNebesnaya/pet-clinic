# REQ-1: CRUD владельца

**User Story.** Как сотрудник клиники, я хочу создавать и редактировать карточки
владельцев, чтобы вести актуальную базу клиентов клиники.

## Acceptance Criteria

- **AC-1.1 (happy)** — отправка формы создания с корректными данными сохраняет
  нового владельца и перенаправляет на его карточку.
- **AC-1.2 (happy)** — отправка формы редактирования существующего владельца с
  корректными данными сохраняет изменения и перенаправляет на карточку.
- **AC-1.3 (negative)** — форма с невалидными данными (пустые обязательные поля,
  некорректный телефон) не сохраняется: пользователь возвращается на форму с
  сообщением об ошибке.
- **AC-1.4 (negative)** — несовпадение ID владельца в форме и в URL отклоняется:
  редирект обратно на форму редактирования, данные не изменяются.

## Traceability

| AC | Тесты |
|---|---|
| AC-1.1 | `OwnerControllerTests.processCreationFormSuccess` |
| AC-1.2 | `OwnerControllerTests.processUpdateOwnerFormSuccess`, `.processUpdateOwnerFormUnchangedSuccess` |
| AC-1.3 | `OwnerControllerTests.processCreationFormHasErrors`, `.processUpdateOwnerFormHasErrors` |
| AC-1.4 | `OwnerControllerTests.processUpdateOwnerFormWithIdMismatch` |
