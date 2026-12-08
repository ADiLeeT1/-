package repository;

import exception.LibraryException;
import model.User;
import model.UserFactory;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class JdbcUserRepository implements UserRepository {

    @Override
    public List<User> findAll() throws LibraryException {
        String sql = "SELECT id, name, login, password, role FROM users";
        List<User> users = new ArrayList<>();
        Connection connection = DatabaseManager.getInstance().getConnection();
        try (PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                users.add(UserFactory.create(
                        resultSet.getString("role"),
                        resultSet.getInt("id"),
                        resultSet.getString("name"),
                        resultSet.getString("login"),
                        resultSet.getString("password")));
            }
        } catch (SQLException e) {
            throw new LibraryException("Ошибка чтения пользователей: " + e.getMessage());
        }
        return users;
    }

    @Override
    public void save(User user) throws LibraryException {
        String sql = "INSERT INTO users (name, login, password, role) VALUES (?, ?, ?, ?)";
        Connection connection = DatabaseManager.getInstance().getConnection();
        try (PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, user.getName());
            statement.setString(2, user.getLogin());
            statement.setString(3, user.getPassword());
            statement.setString(4, user.getRoleCode());
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                keys.next();
                user.setId(keys.getInt(1));
            }
        } catch (SQLException e) {
            throw new LibraryException("Ошибка сохранения пользователя: " + e.getMessage());
        }
    }
}
