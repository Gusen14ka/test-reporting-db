# Автотесты с записью результатов в MySQL

Проект на Java 21 + TestNG + JDBC (без ORM). Он делает две вещи:

1. **Тест-кейс 1 «Добавление новой записи».** Результаты существующих REST API автотестов (`GetPostTest`) автоматически записываются в таблицу `test` базы `union_reporting`. Если проекта, автора или сессии ещё нет в БД, они создаются.
2. **Тест-кейс 2 «Обработка тестовых данных»** (`DataProcessingTest`). Тест выбирает до 10 записей, в id которых есть две одинаковые цифры подряд (`00`, `11`, …, `99`), копирует их с текущим проектом и автором, «прогоняет» копии через мок, обновляет записи в БД, а в конце удаляет копии.

## Требования

- JDK 21
- Maven 3.9+
- MySQL 8 (запущен локально, порт 3306)

## Подготовка

### 1. Восстановить базу из дампа

Дамп в репозиторий не входит, используется дамп заказчика. Он сам создаёт схему `union_reporting` (и пересоздаёт её, если она уже есть):

```bash
mysql -u root -p < dump.sql
```

> В PowerShell перенаправление `<` не работает: выполните команду в `cmd` или используйте `Get-Content dump.sql | mysql -u root -p`.

### 2. Задать учётные данные БД

Логин и пароль к БД не хранятся в репозитории. Они читаются из переменных окружения, имена которых указаны в `src/test/resources/config.json` (`db.userKey`, `db.passwordKey`). По умолчанию это `DB_USER` и `DB_PASSWORD`.

**cmd:**
```cmd
set DB_USER=root
set DB_PASSWORD=your_password
```

**PowerShell:**
```powershell
$env:DB_USER = "root"
$env:DB_PASSWORD = "your_password"
```

**Linux / macOS:**
```bash
export DB_USER=root
export DB_PASSWORD=your_password
```

> При запуске из IntelliJ IDEA переменные задаются в Run Configuration → Environment variables.

### 3. Проверить конфиг (по желанию)

`src/test/resources/config.json`:

| Ключ | Назначение |
|---|---|
| `db.url` | JDBC URL базы; параметр `rewriteBatchedStatements=true` нужен для вставки пачкой одним запросом |
| `db.userKey`, `db.passwordKey` | имена переменных окружения с логином и паролем |
| `report.projectName` | имя текущего проекта (создаётся в `project`, если его нет) |
| `report.authorName`, `report.login`, `report.email` | текущий автор (ищется по уникальному `login`, создаётся, если его нет) |
| `report.env` | имя узла для колонки `test.env`; если пусто, берётся имя машины |
| `report.buildNumberKey` | (необязательно) имя переменной окружения с номером сборки CI, например `BUILD_NUMBER`; если её нет, используется текущее время в мс |
| `mockTestLimitDuration` | максимальная длительность «прогона» в моке, секунды |

Лимит выборки для тест-кейса 2 задаётся в `src/test/resources/test-data/dataProcessingTest.json` (`testDataLimit`).

## Запуск

```bash
mvn test
```

Запуск конкретного теста по имени класса:

```bash
mvn "-Dtest=<Название тестового класса>" test
```

Проверить результат:
```sql
SELECT * FROM union_reporting.test ORDER BY id DESC LIMIT 10;
```

## Устройство

```
src/main/java/org/example/db/
├── DbConnection        — одно соединение на весь прогон (ленивый синглтон)
├── entities/           — модели таблиц: TestModel, Project, Author, Session, Status
├── dao/                — Dao<T, K> с общим CRUD + наследники с SQL под каждую таблицу
├── helpers/
│   ├── QueryExecutor   — вся механика JDBC: PreparedStatement, параметры, ключи, ошибки
│   ├── RunContext      — текущие проект и автор (из конфига, getOrCreate)
│   └── DbTestReporter  — запись результата теста в БД
└── dto/TestReport      — данные о результате теста, независимые от TestNG

src/test/java/org/example/
├── listeners/TestListener  — TestNG-листенер: переводит ITestResult в TestReport
└── tests/
    ├── GetPostTest          — существующие REST API автотесты (тест-кейс 1)
    ├── DataProcessingTest   — тест-кейс 2
    └── MockTestRunner       — мок прогона: случайный статус и время
```

- **Общий CRUD** (`findById`, `findAll`, `findByIds`, `insert`, `insertAll`, `update`, `deleteById`, `deleteByIds`) реализован в `Dao`. Наследники задают только SQL, маппинг строки в модель и параметры вставки.
- **Все запросы через `PreparedStatement`**, ошибки JDBC оборачиваются в `DbException`.
- **Отчётность не роняет тесты:** если БД недоступна или учётные данные не заданы, листенер логирует ошибку, и тесты продолжают выполняться.
- **Одна сессия на прогон:** `session_key` — случайный UUID.

### Тест-кейс 2: решения

- **Предусловия** (`@BeforeMethod`): копии вставляются одним batch-запросом (`insertAll`), так как это подготовка данных.
- **Шаги** (`@Test`): каждая копия обновляется отдельным `update`, как в реальном прогоне, где результаты приходят по одному.
- **Постусловия** (`@AfterMethod(alwaysRun = true)`): копии удаляются одним `DELETE ... WHERE id IN (...)`. Уборка выполняется, даже если тест упал.
- Время в моке обрезается до секунд, потому что `TIMESTAMP` в MySQL хранит целые секунды.
- Batch выполняется одним многострочным `INSERT ... VALUES (...), (...)` благодаря параметру `rewriteBatchedStatements=true` в `db.url`, поэтому копирование атомарно: вставляются либо все копии, либо ни одной.
