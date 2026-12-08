package repository;

import exception.LibraryException;
import model.Author;
import model.Book;

import java.util.List;

public interface BookRepository {

    List<Book> findAll() throws LibraryException;

    List<Author> findAllAuthors() throws LibraryException;

    void save(Book book) throws LibraryException;

    void update(Book book) throws LibraryException;

    void delete(int id) throws LibraryException;
}
