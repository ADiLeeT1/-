package thread;

import exception.LibraryException;
import service.BookService;
import service.LoanService;

import javax.swing.JLabel;
import javax.swing.SwingUtilities;
import java.time.LocalTime;

public class LibraryMonitorTask implements Runnable {
    private static final long INTERVAL_MS = 10000;

    private BookService bookService;
    private LoanService loanService;
    private JLabel statusLabel;
    private volatile boolean running = true;

    public LibraryMonitorTask(BookService bookService, LoanService loanService, JLabel statusLabel) {
        this.bookService = bookService;
        this.loanService = loanService;
        this.statusLabel = statusLabel;
    }

    @Override
    public void run() {
        while (running) {
            showStatus(collectStatus());
            try {
                Thread.sleep(INTERVAL_MS);
            } catch (InterruptedException e) {
                running = false;
            }
        }
    }

    public void stop() {
        running = false;
    }

    private String collectStatus() {
        try {
            return "Всего книг: " + bookService.countAllBooks()
                    + "   |   Доступно: " + bookService.countAvailableBooks()
                    + "   |   Активных выдач: " + loanService.countActiveLoans()
                    + "   |   Просрочено: " + loanService.countOverdueLoans()
                    + "   |   Обновлено: " + LocalTime.now().withNano(0);
        } catch (LibraryException e) {
            return "Мониторинг: " + e.getMessage();
        }
    }

    private void showStatus(final String text) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                statusLabel.setText(text);
            }
        });
    }
}
