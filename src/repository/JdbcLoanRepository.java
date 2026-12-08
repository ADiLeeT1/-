package repository;

import exception.LibraryException;
import model.Author;
import model.Book;
import model.Loan;
import model.User;
import model.UserFactory;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class JdbcLoanRepository implements LoanRepository {

    private static final String SELECT_LOANS =
            "SELECT l.id, l.issue_date, l.due_date, l.confirmed_by, l.status, "
            + "u.id AS user_id, u.name AS user_name, u.login, u.password, u.role, "
            + "b.id AS book_id, b.title, b.genre, b.available, "
            + "a.id AS author_id, a.name AS author_name, a.country "
            + "FROM loans l "
            + "JOIN users u ON l.user_id = u.id "
            + "JOIN books b ON l.book_id = b.id "
            + "JOIN authors a ON b.author_id = a.id ";

    @Override
    public List<Loan> findAll() throws LibraryException {
        return query(SELECT_LOANS + "ORDER BY l.id", 0);
    }

    @Override
    public List<Loan> findByUser(User user) throws LibraryException {
        return query(SELECT_LOANS + "WHERE l.user_id = ? ORDER BY l.id", user.getId());
    }

    @Override
    public void save(Loan loan) throws LibraryException {
        String sql = "INSERT INTO loans (user_id, book_id, issue_date, due_date, confirmed_by, status) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        Connection connection = DatabaseManager.getInstance().getConnection();
        try (PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setInt(1, loan.getUser().getId());
            statement.setInt(2, loan.getBook().getId());
            statement.setString(3, loan.getDetails().getIssueDate().toString());
            statement.setString(4, loan.getDetails().getDueDate().toString());
            statement.setString(5, loan.getDetails().getConfirmedBy());
            statement.setString(6, loan.getDetails().getStatus());
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                keys.next();
                loan.setId(keys.getInt(1));
            }
        } catch (SQLException e) {
            throw new LibraryException("Ошибка оформления выдачи: " + e.getMessage());
        }
    }

    @Override
    public void update(Loan loan) throws LibraryException {
        String sql = "UPDATE loans SET status = ?, confirmed_by = ? WHERE id = ?";
        Connection connection = DatabaseManager.getInstance().getConnection();
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, loan.getDetails().getStatus());
            statement.setString(2, loan.getDetails().getConfirmedBy());
            statement.setInt(3, loan.getId());
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new LibraryException("Ошибка изменения выдачи: " + e.getMessage());
        }
    }

    private List<Loan> query(String sql, int userId) throws LibraryException {
        List<Loan> loans = new ArrayList<>();
        Connection connection = DatabaseManager.getInstance().getConnection();
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            if (userId > 0) {
                statement.setInt(1, userId);
            }
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    loans.add(toLoan(resultSet));
                }
            }
        } catch (SQLException e) {
            throw new LibraryException("Ошибка чтения выдач: " + e.getMessage());
        }
        return loans;
    }

    private Loan toLoan(ResultSet resultSet) throws SQLException, LibraryException {
        User user = UserFactory.create(resultSet.getString("role"), resultSet.getInt("user_id"),
                resultSet.getString("user_name"), resultSet.getString("login"), resultSet.getString("password"));
        Author author = new Author(resultSet.getInt("author_id"),
                resultSet.getString("author_name"), resultSet.getString("country"));
        Book book = new Book(resultSet.getInt("book_id"), resultSet.getString("title"),
                author, resultSet.getString("genre"));
        book.setAvailable(resultSet.getBoolean("available"));
        return new Loan(resultSet.getInt("id"), user, book,
                LocalDate.parse(resultSet.getString("issue_date")),
                LocalDate.parse(resultSet.getString("due_date")),
                resultSet.getString("confirmed_by"),
                resultSet.getString("status"));
    }
}
