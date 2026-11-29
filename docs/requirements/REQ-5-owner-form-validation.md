# REQ-5: валидация формы владельца

**User Story.** Как сотрудник клиники, я хочу, чтобы форма владельца отклоняла
некорректные данные, чтобы база не заполнялась мусорными записями.

**Строгий уровень:** witness-точки happy/edge/negative с честными процентами
покрытия (кандидат на демонстрацию semantic coverage).

## Acceptance Criteria

- **AC-5.1 (happy)** — владелец с заполненными полями и телефоном ровно из 10
  цифр проходит валидацию без нарушений.
- **AC-5.2 (negative)** — пустые обязательные поля (имя, фамилия, адрес, город,
  телефон) отклоняются валидацией.
- **AC-5.3 (edge)** — телефон, содержащий не-цифровые символы или не ровно 10
  цифр, отклоняется.
- **AC-5.4 (edge)** — значения длиннее лимитов колонок (адрес > 255, город > 80)
  отклоняются валидацией.

## Traceability

| AC | Тесты |
|---|---|
| AC-5.1 | `OwnerFormValidationRequirementsTests.shouldValidateFullyPopulatedOwner` (`@Tag("REQ-5")`) |
| AC-5.2 | `OwnerFormValidationRequirementsTests.shouldRejectBlankMandatoryFields` (`@Tag("REQ-5")`), `ValidatorTests` (частично: firstName/lastName) |
| AC-5.3 | `OwnerFormValidationRequirementsTests.shouldRejectInvalidTelephone` (`@Tag("REQ-5")`) |
| AC-5.4 | `OwnerControllerTests.processCreationFormRejectsCityLongerThanColumn`, `.processCreationFormRejectsAddressLongerThanColumn` |
