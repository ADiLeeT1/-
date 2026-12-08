package repository;

import exception.LibraryException;
import model.Author;
import model.Book;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class JdbcBookRepository implements BookRepository {

    @Override
    public List<Book> findAll() throws LibraryException {
        String sql = "SELECT b.id, b.title, b.genre, b.available, a.id AS author_id, a.name, a.country "
                + "FROM books b JOIN authors a ON b.author_id = a.id ORDER BY b.id";
        List<Book> books = new ArrayList<>();
        Connection connection = DatabaseManager.getInstance().getConnection();
        try (PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                Author author = new Author(resultSet.getInt("author_id"),
                        resultSet.getString("name"), resultSet.getString("country"));
                Book book = new Book(resultSet.getInt("id"), resultSet.getString("title"),
                        author, resultSet.getString("genre"));
                book.setAvailable(resultSet.getBoolean("available"));
                books.add(book);
            }
        } catch (SQLException e) {
            throw new LibraryException("Ошибка чтения каталога: " + e.getMessage());
        }
        return books;
    }

    @Override
    public List<Author> findAllAuthors() throws LibraryException {
        String sql = "SELECT id, name, country FROM authors ORDER BY name";
        List<Author> authors = new ArrayList<>();
        Connection connection = DatabaseManager.getInstance().getConnection();
        try (PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                authors.add(new Author(resultSet.getInt("id"),
                        resultSet.getString("name"), resultSet.getString("country")));
            }
        } catch (SQLException e) {
            throw new LibraryException("Ошибка чтения авторов: " + e.getMessage());
        }
        return authors;
    }

    @Override
    public void save(Book book) throws LibraryException {
        String sql = "INSERT INTO books (title, genre, author_id, available) VALUES (?, ?, ?, ?)";
        Connection connection = DatabaseManager.getInstance().getConnection();
        try (PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, book.getTitle());
            statement.setString(2, book.getGenre());
            statement.setInt(3, book.getAuthor().getId());
            statement.setBoolean(4, book.isAvailable());
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                keys.next();
                book.setId(keys.getInt(1));
            }
        } catch (SQLException e) {
            throw new LibraryException("Ошибка добавления книги: " + e.getMessage());
        }
    }

    @Override
    public void update(Book book) throws LibraryException {
        String sql = "UPDATE books SET title = ?, genre = ?, author_id = ?, available = ? WHERE id = ?";
        Connection connection = DatabaseManager.getInstance().getConnection();
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, book.getTitle());
            statement.setString(2, book.getGenre());
            statement.setInt(3, book.getAuthor().getId());
            statement.setBoolean(4, book.isAvailable());
            statement.setInt(5, book.getId());
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new LibraryException("Ошибка изменения книги: " + e.getMessage());
        }
    }

    @Override
    public void delete(int id) throws LibraryException {
        String sql = "DELETE FROM books WHERE id = ?";
        Connection connection = DatabaseManager.getInstance().getConnection();
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new LibraryException("Ошибка удаления книги: " + e.getMessage());
        }
    }
}
