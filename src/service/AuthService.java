package service;

import exception.LibraryException;
import model.Librarian;
import model.User;
import model.UserFactory;
import repository.UserRepository;

import java.util.HashMap;
import java.util.Map;

public class AuthService {
    private UserRepository userRepository;
    private Map<String, User> usersByLogin = new HashMap<>();

    public AuthService(UserRepository userRepository) throws LibraryException {
        this.userRepository = userRepository;
        for (User user : userRepository.findAll()) {
            usersByLogin.put(user.getLogin(), user);
        }
    }

    public synchronized User register(String name, String login, String password, String role)
            throws LibraryException {
        if (name.isEmpty() || login.isEmpty() || password.isEmpty()) {
            throw new LibraryException("Логин и пароль не могут быть пустыми");
        }
        if (usersByLogin.containsKey(login)) {
            throw new LibraryException("Логин «" + login + "» уже занят");
        }
        User user = UserFactory.create(role, 0, name, login, password);
        userRepository.save(user);
        usersByLogin.put(login, user);
        return user;
    }

    public synchronized User login(String login, String password) throws LibraryException {
        User user = usersByLogin.get(login);
        if (user == null || !user.getPassword().equals(password)) {
            throw new LibraryException("Неверный логин или пароль");
        }
        return user;
    }

    public synchronized Librarian findLibrarianFor(User user) throws LibraryException {
        if (user instanceof Librarian) {
            return (Librarian) user;
        }
        for (User candidate : usersByLogin.values()) {
            if (candidate instanceof Librarian) {
                return (Librarian) candidate;
            }
        }
        throw new LibraryException("В системе нет библиотекаря для подтверждения выдачи");
    }
}
