package service;

import exception.LibraryException;
import model.Author;
import model.Book;
import repository.BookRepository;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class BookService {
    private BookRepository bookRepository;
    private Map<Integer, Book> booksById = new HashMap<>();
    private Set<String> genres = new HashSet<>();

    public BookService(BookRepository bookRepository) throws LibraryException {
        this.bookRepository = bookRepository;
        for (Book book : bookRepository.findAll()) {
            booksById.put(book.getId(), book);
        }
        rebuildGenres();
    }

    public synchronized List<Book> findBooks(String titlePart, String genre) {
        List<Book> result = new ArrayList<>();
        String text = titlePart.trim().toLowerCase();
        Iterator<Book> iterator = booksById.values().iterator();
        while (iterator.hasNext()) {
            Book book = iterator.next();
            boolean titleMatches = book.getTitle().toLowerCase().contains(text);
            boolean genreMatches = genre == null || book.getGenre().equals(genre);
            if (titleMatches && genreMatches) {
                result.add(book);
            }
        }
        return result;
    }

    public synchronized List<Book> getAvailableBooks() {
        List<Book> result = new ArrayList<>();
        for (Book book : booksById.values()) {
            if (book.isAvailable()) {
                result.add(book);
            }
        }
        return result;
    }

    public synchronized Set<String> getGenres() {
        return new HashSet<>(genres);
    }

    public synchronized List<Author> getAuthors() throws LibraryException {
        return bookRepository.findAllAuthors();
    }

    public synchronized Book findById(int id) throws LibraryException {
        Book book = booksById.get(id);
        if (book == null) {
            throw new LibraryException("Книга с ID " + id + " не найдена");
        }
        return book;
    }

    public synchronized void addBook(String title, String genre, Author author) throws LibraryException {
        checkInput(title, genre, author);
        Book book = new Book(0, title.trim(), author, genre.trim());
        bookRepository.save(book);
        booksById.put(book.getId(), book);
        genres.add(book.getGenre());
    }

    public synchronized void updateBook(int id, String title, String genre, Author author, boolean available)
            throws LibraryException {
        checkInput(title, genre, author);
        Book book = findById(id);
        book.setTitle(title.trim());
        book.setGenre(genre.trim());
        book.setAuthor(author);
        book.setAvailable(available);
        bookRepository.update(book);
        rebuildGenres();
    }

    public synchronized void deleteBook(int id) throws LibraryException {
        Book book = findById(id);
        if (!book.isAvailable()) {
            throw new LibraryException("Нельзя удалить «" + book.getTitle() + "»: книга сейчас выдана");
        }
        bookRepository.delete(id);
        booksById.remove(id);
        rebuildGenres();
    }

    public synchronized void setAvailable(int bookId, boolean available) throws LibraryException {
        Book book = findById(bookId);
        book.setAvailable(available);
        bookRepository.update(book);
    }

    public synchronized int countAllBooks() {
        return booksById.size();
    }

    public synchronized int countAvailableBooks() {
        return getAvailableBooks().size();
    }

    private void rebuildGenres() {
        genres.clear();
        for (Book book : booksById.values()) {
            genres.add(book.getGenre());
        }
    }

    private void checkInput(String title, String genre, Author author) throws LibraryException {
        if (title.trim().isEmpty() || genre.trim().isEmpty()) {
            throw new LibraryException("Название и жанр не могут быть пустыми");
        }
        if (author == null) {
            throw new LibraryException("Выберите автора");
        }
    }
}
