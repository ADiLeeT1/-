# Библиотека — Релиз 2.0

Java 17 · Swing · SQLite (`library.db`) · чистый JDBC

## Запуск

1. В IntelliJ IDEA: **File → Open** → папка `LibraryMVP`.
2. Запустите `src/app/Main.java`, откроется окно входа (GUI).
3. Резервный консольный режим: **Run → Edit Configurations → Program arguments:** `console`.

При первом запуске в корне проекта создаётся `library.db` с таблицами и стартовыми данными:

| Логин | Пароль | Роль |
|---|---|---|
| `admin` | `admin` | Библиотекарь |
| `student` | `1234` | Студент |

Чтобы вернуть базу к начальному состоянию, удалите `library.db` и запустите программу снова.

## Драйвер sqlite-jdbc

Драйвер уже лежит в `lib/sqlite-jdbc-3.53.2.1.jar` и подключён в `LibraryMVP.iml`, поэтому ничего делать не нужно. Если IntelliJ всё же пишет `No suitable driver found for jdbc:sqlite`:

1. **File → Project Structure → Modules → Dependencies**.
2. Нажмите **+ → JARs or Directories** и выберите `lib/sqlite-jdbc-3.53.2.1.jar`. Можно и так: **+ → Library → From Maven** → `org.xerial:sqlite-jdbc:3.53.2.1`.
3. Нажмите **OK** и запустите `Main` ещё раз.

## Пакеты

| Пакет | Классы |
|---|---|
| `app` | `Main` |
| `model` | `User`, `Student`, `Librarian`, `Author`, `Book`, `Loan`, `LoanDetails`, `UserFactory` |
| `repository` | `DatabaseManager`, `UserRepository`, `BookRepository`, `LoanRepository`, `JdbcUserRepository`, `JdbcBookRepository`, `JdbcLoanRepository` |
| `service` | `AuthService`, `BookService`, `LoanService` |
| `thread` | `LibraryMonitorTask` |
| `ui` | `LoginFrame`, `MainFrame`, `CatalogPanel`, `LoansPanel`, `BookForm`, `LibraryApp` (консоль) |
| `exception` | `LibraryException` |
