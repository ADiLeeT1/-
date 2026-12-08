package repository;

import exception.LibraryException;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseManager {
    private static final String URL = "jdbc:sqlite:library.db";

    private static DatabaseManager instance;
    private Connection connection;

    private DatabaseManager() throws LibraryException {
        try {
            connection = DriverManager.getConnection(URL);
            try (Statement statement = connection.createStatement()) {
                statement.execute("PRAGMA foreign_keys = ON");
                createTables(statement);
                if (isEmpty(statement)) {
                    insertStartData(statement);
                }
            }
        } catch (SQLException e) {
            throw new LibraryException("Не удалось открыть базу данных: " + e.getMessage());
        }
    }

    public static synchronized DatabaseManager getInstance() throws LibraryException {
        if (instance == null) {
            instance = new DatabaseManager();
        }
        return instance;
    }

    public Connection getConnection() {
        return connection;
    }

    private void createTables(Statement statement) throws SQLException {
        statement.execute("CREATE TABLE IF NOT EXISTS users ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "name TEXT NOT NULL, "
                + "login TEXT NOT NULL UNIQUE, "
                + "password TEXT NOT NULL, "
                + "role TEXT NOT NULL)");
        statement.execute("CREATE TABLE IF NOT EXISTS authors ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "name TEXT NOT NULL, "
                + "country TEXT NOT NULL)");
        statement.execute("CREATE TABLE IF NOT EXISTS books ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "title TEXT NOT NULL, "
                + "genre TEXT NOT NULL, "
                + "author_id INTEGER NOT NULL REFERENCES authors(id), "
                + "available INTEGER NOT NULL DEFAULT 1)");
        statement.execute("CREATE TABLE IF NOT EXISTS loans ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "user_id INTEGER NOT NULL REFERENCES users(id), "
                + "book_id INTEGER NOT NULL REFERENCES books(id) ON DELETE CASCADE, "
                + "issue_date TEXT NOT NULL, "
                + "due_date TEXT NOT NULL, "
                + "confirmed_by TEXT NOT NULL, "
                + "status TEXT NOT NULL)");
    }

    private boolean isEmpty(Statement statement) throws SQLException {
        try (ResultSet resultSet = statement.executeQuery("SELECT COUNT(*) FROM users")) {
            resultSet.next();
            return resultSet.getInt(1) == 0;
        }
    }

    private void insertStartData(Statement statement) throws SQLException {
        statement.execute("INSERT INTO users (name, login, password, role) VALUES "
                + "('Айгуль', 'admin', 'admin', 'LIBRARIAN'), "
                + "('Ерлан', 'student', '1234', 'STUDENT')");
        statement.execute("INSERT INTO authors (id, name, country) VALUES "
                + "(1, 'Абай Кунанбаев', 'Казахстан'), "
                + "(2, 'Мухтар Ауэзов', 'Казахстан'), "
                + "(3, 'Лев Толстой', 'Россия'), "
                + "(4, 'Джордж Оруэлл', 'Великобритания')");
        statement.execute("INSERT INTO books (title, genre, author_id) VALUES "
                + "('Слова назидания', 'Философия', 1), "
                + "('Путь Абая', 'Роман-эпопея', 2), "
                + "('Война и мир', 'Роман', 3), "
                + "('Анна Каренина', 'Роман', 3), "
                + "('1984', 'Антиутопия', 4), "
                + "('Скотный двор', 'Сатира', 4)");
    }
}
