package ui;

import exception.LibraryException;
import model.Book;
import model.Librarian;
import model.Loan;
import model.User;
import model.UserFactory;
import service.AuthService;
import service.BookService;
import service.LoanService;

import java.util.List;
import java.util.Scanner;

public class LibraryApp {
    private Scanner scanner = new Scanner(System.in);
    private AuthService authService;
    private BookService bookService;
    private LoanService loanService;
    private User currentUser;

    public LibraryApp(AuthService authService, BookService bookService, LoanService loanService) {
        this.authService = authService;
        this.bookService = bookService;
        this.loanService = loanService;
    }

    public void run() {
        boolean running = true;
        while (running) {
            System.out.println("\n=== Библиотека ===");
            System.out.println("1. Регистрация");
            System.out.println("2. Вход");
            System.out.println("3. Выход");
            try {
                int choice = readInt("Выберите пункт: ");
                if (choice == 1) {
                    register();
                } else if (choice == 2) {
                    login();
                } else if (choice == 3) {
                    running = false;
                    System.out.println("До свидания!");
                } else {
                    System.out.println("Нет такого пункта меню");
                }
            } catch (LibraryException e) {
                System.out.println("Ошибка: " + e.getMessage());
            } catch (NumberFormatException e) {
                System.out.println("Ошибка: нужно ввести число");
            }
        }
    }

    private void register() throws LibraryException {
        String name = readLine("Имя: ");
        String login = readLine("Логин: ");
        String password = readLine("Пароль: ");
        authService.register(name, login, password, UserFactory.STUDENT);
        System.out.println("Регистрация успешна. Теперь войдите в систему.");
    }

    private void login() throws LibraryException {
        String login = readLine("Логин: ");
        String password = readLine("Пароль: ");
        currentUser = authService.login(login, password);
        System.out.println("Добро пожаловать, " + currentUser.getName() + " (" + currentUser.getRole() + ")!");
        mainMenu();
    }

    private void mainMenu() {
        while (currentUser != null) {
            System.out.println("\n=== Главное меню ===");
            System.out.println("1. Доступные книги");
            System.out.println("2. Взять книгу");
            System.out.println("3. Вернуть книгу");
            System.out.println("4. Моя история выдач");
            System.out.println("5. Выйти из аккаунта");
            try {
                int choice = readInt("Выберите пункт: ");
                if (choice == 1) {
                    showAvailableBooks();
                } else if (choice == 2) {
                    borrowBook();
                } else if (choice == 3) {
                    returnBook();
                } else if (choice == 4) {
                    showLoanHistory();
                } else if (choice == 5) {
                    currentUser = null;
                    System.out.println("Вы вышли из аккаунта");
                } else {
                    System.out.println("Нет такого пункта меню");
                }
            } catch (LibraryException e) {
                System.out.println("Ошибка: " + e.getMessage());
            } catch (NumberFormatException e) {
                System.out.println("Ошибка: нужно ввести число");
            }
        }
    }

    private void showAvailableBooks() {
        List<Book> books = bookService.getAvailableBooks();
        if (books.isEmpty()) {
            System.out.println("Свободных книг нет");
            return;
        }
        for (Book book : books) {
            System.out.println(book);
        }
    }

    private void borrowBook() throws LibraryException {
        int bookId = readInt("ID книги: ");
        Book book = bookService.findById(bookId);
        Librarian librarian = authService.findLibrarianFor(currentUser);
        Loan loan = loanService.borrowBook(currentUser, book, librarian);
        System.out.println("Книга выдана. " + loan);
    }

    private void returnBook() throws LibraryException {
        int loanId = readInt("ID выдачи: ");
        loanService.returnBook(currentUser, loanId);
        System.out.println("Книга возвращена");
    }

    private void showLoanHistory() throws LibraryException {
        List<Loan> loans = loanService.getUserLoans(currentUser);
        if (loans.isEmpty()) {
            System.out.println("История выдач пуста");
            return;
        }
        for (Loan loan : loans) {
            System.out.println(loan);
        }
    }

    private String readLine(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

    private int readInt(String prompt) {
        return Integer.parseInt(readLine(prompt));
    }
}
