package repository;

import exception.LibraryException;
import model.User;

import java.util.List;

public interface UserRepository {

    List<User> findAll() throws LibraryException;

    void save(User user) throws LibraryException;
}
