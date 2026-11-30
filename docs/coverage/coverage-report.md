# Coverage Report: REQ-1..5

Демо-артефакт по тестовому заданию «semantic coverage»: анализ покрытия пяти требований
(`docs/requirements/REQ-1..5.md`) тестами кодовой базы.

## Как получен отчёт

Клаимы = Acceptance Criteria (AC) из REQ-файлов. По каждому клаиму вынесен вердикт
(Covered / Partially / Not covered) с evidence-тройкой: (1) цитата клаима, (2) `file:line`
теста и ключевые ассерты, (3) rationale — почему ассерты подтверждают клаим.

Каждый вердикт опирается на проверяемые цитаты: имя тест-метода, путь и номер строки
существуют в коде (проверено grep-сверкой по всем 5 REQ-файлам), каждый вердикт
перепроверяется руками за минуту по приведённым цитатам.

Уровень доказательства E0–E4:

| Уровень | Значение |
|---|---|
| E4 | Автоматический артефакт прототипа (CI-отчёт) — в демо отсутствует, прототип не реализован |
| E3 | Детерминированный сигнал: witness-тег `@Tag("REQ-x")` + точный ассерт, либо корроборация двумя слоями (web + service/repository) |
| E2 | Семантическое соответствие с проверенными цитатами (`file:line`), без тега, один слой |
| E1 | Единственный прогон без корроборации, ассерты покрывают клаим не полностью |
| E0 | Автотеста нет; поведение подтверждается только кодом/ручной проверкой |

**Честная пометка о происхождении вердиктов.** Конвейер (retrieval → pre-check →
LLM-judge с единогласием k≥3 → мутационный аудит) спроектирован, но **не автоматизирован
в этой итерации** — цифры ниже получены не прогоном программы. Что сделано фактически:
(1) существование каждой цитаты — имени тест-метода и `file:line` — сверено с исходным
кодом детерминированно (этот слой переносится в прототип без изменений);
(2) вердикты покрытия — **однократный LLM-анализ** по методике (претенденты из
трассировок REQ-файлов, подтверждение чтением тел тестов) — по шкале самой методики
это уровни E1/E2, без k≥3 и без исполнения мутантов;
(3) статус тестов репозитория — реальный полный прогон `mvn test`: 89 тест-методов
(88 `@Test` + 1 `@ParameterizedTest`), с развёрткой параметров 92 выполнения, зелёный,
перепроверен перед публикацией этого отчёта. Автоматизация вердиктов — предмет прототипа:
его запуск даст те же таблицы машинно, с единогласием и kill rate.

## Сводная таблица по ТЗ

| Requirement | Coverage | Tests | Confidence | Evidence |
|---|---|---|---|---|
| **REQ-1: CRUD владельца** — создание/редактирование карточек, negative-кейсы формы | **100%** — 4/4 AC covered | `OwnerControllerTests`: `processCreationFormSuccess` (L119), `processCreationFormHasErrors` (L130), `processUpdateOwnerFormSuccess` (L255), `processUpdateOwnerFormUnchangedSuccess` (L267), `processUpdateOwnerFormHasErrors` (L274), `processUpdateOwnerFormWithIdMismatch` (L303) | **E2** — семантика с проверенными цитатами: все тесты `@WebMvcTest` на моках (`@MockitoBean OwnerRepository`), web-слой без тега | Happy-path: редирект 3xx на карточку (`redirect:/owners/{ownerId}`); mismatch ID: редирект на форму + flash-error (проверка `OwnerController.java:161-164`). Ограничение: сохранение в БД не ассертится (мок-репозиторий) |
| **REQ-2: поиск владельца по фамилии** — точное/частичное совпадение, регистр, пробелы, пустой запрос | **100%** — 6/6 AC covered | `OwnerSearchRequirementsTests` (`@Tag("REQ-2")`): `shouldFindOwnersByLastNamePrefix` (L31), `shouldFindOwnersRegardlessOfLastNameCase` (L39); `ClinicServiceTests.shouldFindOwnersByLastName` (L90); `OwnerControllerTests`: `processFindFormIgnoresSurroundingWhitespace` (L204), `processFindFormNoOwnersFound` (L230), `processFindFormWithWhitespaceOnlyLastNameReturnsAllOwners` (L218) | **E3** — детерминированный сигнал: тег+ассерт; регистронезависимость подтверждена реальным SQL на H2 | `OwnerRepository.java:47` — `lower(o.lastName) LIKE lower(concat(:lastName,'%'))`; witness: «Dav»→`hasSize(2)`, «davis»→2×`isEqualTo("Davis")` (`OwnerSearchRequirementsTests.java:34,42-43`); web-кейсы: verify по `eq("Franklin")`/`eq("")`, поле `lastName` с кодом `notFound` |
| **REQ-3: карточка владельца** — данные+питомцы+визиты, владелец без питомцев, несуществующий ID | **33%** — 1/3 AC covered, 2 Not covered | `OwnerControllerTests.showOwner` (L288); `ClinicServiceTests.shouldFindSingleOwnerWithPet` (L99). AC-3.2 и AC-3.3 — тестов нет | AC-3.1: **E2**; гэпы: **E0** | `showOwner`: pets `not(empty())` + visits `hasSize(greaterThan(0))` (L296-298). Гэп AC-3.3: `OwnerController.java:182-183` бросает `IllegalArgumentException("Owner not found...")`, но автотеста нет. Гэп AC-3.2: владелец без питомцев в сид-данных есть (owners id=7, `db/h2/data.sql:31`), теста нет; трассировка REQ-3 ссылается на несуществующий `OwnerRepositoryRequirementsTests` |
| **REQ-4: добавление визита питомцу** — сохранение, дата в будущем, несуществующий petId | **100%** — 3/3 AC covered | `VisitControllerTests`: `processNewVisitFormSuccess` (L76), `processNewVisitFormHasErrorsWhenVisitDateIsNotInFuture` (L97); `OwnerVisitRequirementsTests` (`@Tag("REQ-4")`): `shouldRejectVisitForUnknownPetId` (L41) | **E3** — детерминированный сигнал: тег+ассерт (точный текст ошибки + пост-условие) | Happy: дата `now+1`, редирект `redirect:/owners/{ownerId}`; дата не в будущем → fieldError `date` (код ветки — `VisitController.java:100-102`); unknown petId=999 → `IllegalArgumentException("Invalid Pet identifier!")` + visits пусты (`OwnerVisitRequirementsTests.java:46-48`) |
| **REQ-5: валидация формы владельца** — happy 10 цифр, пустые поля, некорректный телефон, лимиты длины | **100%** — 4/4 AC covered | `OwnerFormValidationRequirementsTests` (`@Tag("REQ-5")`): `shouldValidateFullyPopulatedOwner` (L48), `shouldRejectBlankMandatoryFields` (L55), `shouldRejectInvalidTelephone` (L62, параметризованный); `OwnerControllerTests`: `processCreationFormRejectsCityLongerThanColumn` (L141), `processCreationFormRejectsAddressLongerThanColumn` (L156); `ValidatorTests` (частично) | **E3** — детерминированный сигнал: тег+ассерт; корроборация web-слоем и `ValidatorTests` | Happy: `violations` пусты (L51); пустые поля: `containsExactlyInAnyOrder("firstName","lastName","address","city","telephone")` (L58-59); телефон: `@ValueSource` 4 невалидных значения → ровно 1 нарушение по `telephone` (L63, 70-71); длина: city 81 символ / address 256 → код ошибки `Size` |

**Итого: 18/20 AC covered (90%).** Undetermined-вердиктов нет — все клаимы получили
определённый вердикт; непокрытые входят в знаменатель.

## Разбор по клаимам

### REQ-1: CRUD владельца — 4/4 covered

- **AC-1.1 (happy: создание сохраняет и редиректит на карточку)** — Covered, E2.
  Цитата клаима: «отправка формы создания с корректными данными сохраняет нового
  владельца и перенаправляет на его карточку».
  Тест: `OwnerControllerTests.java:119-127` — `post("/owners/new")` со всеми полями →
  `status().is3xxRedirection()`.
  Rationale: web-слой подтверждает приём валидной формы редиректом; целевой URL карточки
  не заассерчен (только 3xx), сохранение — на моке. Корроборант вне трассировки:
  `ClinicServiceTests.shouldInsertOwner` (L111-126) — вставка через репозиторий в H2,
  id генерируется.
- **AC-1.2 (happy: редактирование сохраняет и редиректит)** — Covered, E2.
  Тесты: `OwnerControllerTests.java:255-264` — `post("/owners/{id}/edit")` →
  `view().name("redirect:/owners/{ownerId}")`; `:267-271` — повторная отправка без
  изменений → тот же редирект.
  Rationale: редирект именно на карточку заассерчен текстом view name. Корроборант вне
  трассировки: `ClinicServiceTests.shouldUpdateOwner` (L130-145).
- **AC-1.3 (negative: невалидная форма не сохраняется)** — Covered, E2.
  Тесты: `OwnerControllerTests.java:130-138` — post без `address`/`telephone` →
  `attributeHasFieldErrors("owner","address","telephone")` + возврат
  `createOrUpdateOwnerForm`; `:274-285` — то же для редактирования.
  Rationale: возврат на форму с ошибками полей — ровно поведение клаима.
- **AC-1.4 (negative: mismatch ID отклоняется)** — Covered, E2.
  Тест: `OwnerControllerTests.java:303-320` — flashAttr owner с `id=2` при path id=1 →
  `redirectedUrl("/owners/1/edit")` + `flash().attributeExists("error")`.
  Rationale: соответствует ветке `OwnerController.java:161-164`
  (`!Objects.equals(owner.getId(), ownerId)` → flash-error + redirect на форму).

### REQ-2: поиск по фамилии — 6/6 covered

- **AC-2.1 (точная фамилия находит владельца)** — Covered, E3.
  Тест: `ClinicServiceTests.java:90-96` — `findByLastNameStartingWith("Davis")` →
  `hasSize(2)`; `"Daviss"` → `isEmpty()`.
  Rationale: реальный SQL на H2-сид-данных (Betty и Harold Davis, `db/h2/data.sql:26,28`);
  отрицательный прогон исключает совпадение по подстроке.
- **AC-2.2 (префикс возвращает всех с этим началом)** — Covered, E3.
  Тест: `OwnerSearchRequirementsTests.java:31-36` (witness, `@Tag("REQ-2")` на L22) —
  `"Dav"` → `hasSize(2)` + `allSatisfy(...startsWith("Dav"))`.
  Rationale: и размер, и пост-условие для каждого элемента.
- **AC-2.3 (регистр запроса не влияет)** — Covered, E3.
  Тест: `OwnerSearchRequirementsTests.java:39-44` — `"davis"` → `hasSize(2)` +
  `allSatisfy(...isEqualTo("Davis"))`.
  Rationale: механизм — `OwnerRepository.java:47`:
  `lower(o.lastName) LIKE lower(concat(:lastName,'%'))` — регистр нейтрализуется в SQL,
  не коллацией СУБД; тест на реальном репозитории (H2) это подтверждает.
- **AC-2.4 (пробелы вокруг запроса игнорируются)** — Covered, E2.
  Тест: `OwnerControllerTests.java:204-215` — для `" Franklin"`, `"Franklin "`,
  `" Franklin "` → редирект на карточку; `verify(...times(3)).findByLastNameStartingWith(eq("Franklin"), ...)`.
  Rationale: trimming подтверждён точным значением аргумента репозитория.
- **AC-2.5 (нет совпадений → форма с «not found»)** — Covered, E2.
  Тест: `OwnerControllerTests.java:230-239` — `"Unknown Surname"` →
  `attributeHasFieldErrorCode("owner","lastName","notFound")` + view `owners/findOwners`.
  Rationale: без списка, с ошибкой поля — по клаиму. Корроборант вне трассировки:
  `OwnerSearchRequirementsTests.shouldReturnNoOwnersWhenNothingMatches` (L47-51) —
  репозиторий возвращает пустой результат.
- **AC-2.6 (пустой запрос → все владельцы)** — Covered, E2.
  Тест: `OwnerControllerTests.java:218-227` — `lastName="   "` →
  `verify(...).findByLastNameStartingWith(eq(""), ...)` + view `owners/ownersList`.
  Rationale: whitespace-only нормализуется в пустую строку, список возвращается.

### REQ-3: карточка владельца — 1/3 covered

- **AC-3.1 (карточка: данные, питомцы, визиты)** — Covered, E2.
  Тесты: `OwnerControllerTests.java:288-300` — все поля + `pets` не пусты + visits
  `hasSize(greaterThan(0))` + view `owners/ownerDetails`; `ClinicServiceTests.java:99-107`
  — `findById(1)` → Franklin, 1 питомец, тип `cat` (реальная БД).
  Rationale: web-отображение и загрузка агрегата подтверждены в двух слоях.
- **AC-3.2 (владелец без питомцев открывается без ошибок)** — **Not covered, E0**.
  Теста нет. Уточнение против трассировки REQ-3: владелец без питомцев в сид-данных
  **есть** — owners id=7 Jeff Black (`db/h2/data.sql:31`; среди `INSERT INTO pets`
  нет `owner_id=7`). Гэп — отсутствие автотеста, а не данных. Ссылка трассировки на
  `OwnerRepositoryRequirementsTests` битая: файла в репозитории нет.
- **AC-3.3 (несуществующий ID → ошибка «Owner not found»)** — **Not covered, E0**.
  Теста нет. Поведение есть в коде: `OwnerController.java:182-183` —
  `orElseThrow(() -> new IllegalArgumentException("Owner not found with id: ..."))`.
  Задокументированный гэп в REQ-3 подтверждён.

### REQ-4: добавление визита — 3/3 covered

- **AC-4.1 (валидный визит сохраняется и привязывается)** — Covered, E3.
  Тесты: `VisitControllerTests.java:76-84` — post с датой `now+1` и описанием →
  `redirect:/owners/{ownerId}`; witness `OwnerVisitRequirementsTests.shouldAddVisitToOwnedPet`
  (L30-38, `@Tag("REQ-4")` на L16) — `owner.addVisit(1, visit)` →
  `containsExactly(visit)` — не включён в трассировку REQ-4, но покрывает клаим на уровне
  доменной модели.
  Rationale: web-слой + доменная модель; корроборант вне трассировки —
  `ClinicServiceTests.shouldAddNewVisitForPet` (L219-235): сохранение в H2, id визита
  генерируется.
- **AC-4.2 (прошедшая/сегодняшняя дата отклоняется)** — Covered, E2.
  Тест: `VisitControllerTests.java:97-107` — дата `LocalDate.now()` →
  `attributeHasFieldErrorCode("visit","date","typeMismatch.visitDate")` + возврат формы.
  Rationale: ветка `VisitController.java:100-102`
  (`!visit.getDate().isAfter(LocalDate.now())` → `rejectValue`) едина для «сегодня» и
  «прошлое»; тест прогоняет граничный случай «сегодня». Отдельного прогона с прошедшей
  датой нет — детерминизм той же ветки принят по цитате кода.
- **AC-4.3 (несуществующий petId → «Invalid Pet identifier»)** — Covered, E3.
  Тест: `OwnerVisitRequirementsTests.java:41-49` — `addVisit(999, visit)` →
  `IllegalArgumentException` с текстом `"Invalid Pet identifier!"` + пост-условие
  «визит не создан» (`visits` пусты).
  Rationale: точное сообщение (`Owner.java:183` — `Assert.notNull(pet, ...)`) и
  пост-условие. Оговорка: покрыт доменный уровень; HTTP-ветка
  `VisitController.loadPetWithVisit` (`VisitController.java:70-74`) с другим текстом
  ошибки автотестом не прогоняется.

### REQ-5: валидация формы — 4/4 covered

- **AC-5.1 (полная форма с телефоном из 10 цифр валидна)** — Covered, E3.
  Тест: `OwnerFormValidationRequirementsTests.java:48-52` (`@Tag("REQ-5")` на L24) —
  `validOwner()` (телефон `"6085551023"`, L43) → `assertThat(violations).isEmpty()`.
- **AC-5.2 (пустые обязательные поля отклоняются)** — Covered, E3.
  Тест: `OwnerFormValidationRequirementsTests.java:55-60` — `new Owner()` →
  `containsExactlyInAnyOrder("firstName","lastName","address","city","telephone")` —
  ровно пять обязательных полей. Корроборант: `ValidatorTests` (L48-49, L64-65) —
  firstName/lastName по отдельности.
- **AC-5.3 (телефон не 10 цифр/с не-цифрами отклоняется)** — Covered, E3.
  Тест: `OwnerFormValidationRequirementsTests.java:62-72` —
  `@ValueSource(strings = {"60855510a3","608555102","60855510234","608-55-1023"})` →
  ровно 1 нарушение, путь `telephone`. Четыре класса некорректности: буква, 9 цифр,
  11 цифр, дефисы.
- **AC-5.4 (длина сверх лимитов колонок отклоняется)** — Covered, E3.
  Тесты: `OwnerControllerTests.java:141-153` — city `"C".repeat(81)` → код `Size`;
  `:156-168` — address `"A".repeat(256)` → код `Size`.
  Rationale: границы лимитов (city 80, address 255) через web-слой с точным кодом
  ошибки валидации.

## Самопроверка

Каждая цитата отчёта сверена с кодом (grep по имени метода и строке): все упомянутые
тест-методы существуют, номера строк соответствуют текущему `origin/main`. Расхождения,
обнаруженные при сверке с ручными трассировками REQ-файлов:

1. REQ-3 (AC-3.2): ссылка на `OwnerRepositoryRequirementsTests` — файл отсутствует.
2. REQ-3 (AC-3.2): формулировка «владелец без питомцев в данных отсутствует» неверна —
   такой владелец есть (owners id=7); отсутствует тест.
3. REQ-2/REQ-4: witness-тесты `shouldReturnNoOwnersWhenNothingMatches` и
   `shouldAddVisitToOwnedPet` не включены в трассировки, хотя покрывают AC-2.5/AC-4.1
   на смежном уровне.
