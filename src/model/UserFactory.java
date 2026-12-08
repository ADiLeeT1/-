package model;

import exception.LibraryException;

public class UserFactory {
    public static final String STUDENT = "STUDENT";
    public static final String LIBRARIAN = "LIBRARIAN";

    public static User create(String role, int id, String name, String login, String password)
            throws LibraryException {
        if (STUDENT.equals(role)) {
            return new Student(id, name, login, password);
        }
        if (LIBRARIAN.equals(role)) {
            return new Librarian(id, name, login, password);
        }
        throw new LibraryException("Неизвестная роль: " + role);
    }
}
