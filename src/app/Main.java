package app;

import exception.LibraryException;
import repository.BookRepository;
import repository.DatabaseManager;
import repository.JdbcBookRepository;
import repository.JdbcLoanRepository;
import repository.JdbcUserRepository;
import repository.LoanRepository;
import repository.UserRepository;
import service.AuthService;
import service.BookService;
import service.LoanService;
import ui.LibraryApp;
import ui.LoginFrame;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

public class Main {

    public static void main(String[] args) {
        boolean consoleMode = args.length > 0 && args[0].equals("console");
        try {
            DatabaseManager.getInstance();

            UserRepository userRepository = new JdbcUserRepository();
            BookRepository bookRepository = new JdbcBookRepository();
            LoanRepository loanRepository = new JdbcLoanRepository();

            AuthService authService = new AuthService(userRepository);
            BookService bookService = new BookService(bookRepository);
            LoanService loanService = new LoanService(loanRepository, bookService);

            if (consoleMode) {
                new LibraryApp(authService, bookService, loanService).run();
            } else {
                startGui(authService, bookService, loanService);
            }
        } catch (LibraryException e) {
            System.out.println("Ошибка запуска: " + e.getMessage());
            if (!consoleMode) {
                JOptionPane.showMessageDialog(null, e.getMessage(), "Ошибка запуска", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private static void startGui(final AuthService authService, final BookService bookService,
                                 final LoanService loanService) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                new LoginFrame(authService, bookService, loanService).setVisible(true);
            }
        });
    }
}
