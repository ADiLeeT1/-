package ui;

import exception.LibraryException;
import model.Librarian;
import model.User;
import service.AuthService;
import service.BookService;
import service.LoanService;
import thread.LibraryMonitorTask;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;
import java.awt.BorderLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

public class MainFrame extends JFrame {
    private AuthService authService;
    private BookService bookService;
    private LoanService loanService;

    private JTabbedPane tabs = new JTabbedPane();
    private CatalogPanel catalogPanel;
    private LoansPanel loansPanel;
    private JLabel statusLabel = new JLabel("Мониторинг запускается...");

    private LibraryMonitorTask monitorTask;
    private Thread monitorThread;

    public MainFrame(User user, AuthService authService, BookService bookService, LoanService loanService)
            throws LibraryException {
        super("Библиотека — " + user.getName());
        this.authService = authService;
        this.bookService = bookService;
        this.loanService = loanService;

        Librarian librarian = authService.findLibrarianFor(user);
        catalogPanel = new CatalogPanel(user, librarian, bookService, loanService);
        loansPanel = new LoansPanel(user, loanService);
        tabs.addTab("Catalog", catalogPanel);
        tabs.addTab("My Loans", loansPanel);
        tabs.addChangeListener(new ChangeListener() {
            @Override
            public void stateChanged(ChangeEvent e) {
                refreshSelectedTab();
            }
        });

        add(createTopPanel(user), BorderLayout.NORTH);
        add(tabs, BorderLayout.CENTER);
        statusLabel.setBorder(BorderFactory.createEmptyBorder(4, 10, 4, 10));
        add(statusLabel, BorderLayout.SOUTH);

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                stopMonitor();
            }
        });
        setSize(950, 520);
        setLocationRelativeTo(null);

        catalogPanel.refresh();
        startMonitor();
    }

    private JPanel createTopPanel(User user) {
        JButton logoutButton = new JButton("Logout");
        logoutButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                logout();
            }
        });
        JPanel top = new JPanel(new BorderLayout());
        top.setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));
        top.add(new JLabel("Пользователь: " + user.getName()
                + "   |   Роль: " + user.getRole()
                + "   |   Лимит выдачи: " + user.getMaxLoanLimit() + " книг"), BorderLayout.WEST);
        top.add(logoutButton, BorderLayout.EAST);
        return top;
    }

    private void startMonitor() {
        monitorTask = new LibraryMonitorTask(bookService, loanService, statusLabel);
        monitorThread = new Thread(monitorTask, "library-monitor");
        monitorThread.setDaemon(true);
        monitorThread.start();
    }

    private void stopMonitor() {
        monitorTask.stop();
        monitorThread.interrupt();
    }

    private void refreshSelectedTab() {
        if (tabs.getSelectedComponent() == loansPanel) {
            loansPanel.refresh();
        } else {
            catalogPanel.refresh();
        }
    }

    private void logout() {
        stopMonitor();
        dispose();
        new LoginFrame(authService, bookService, loanService).setVisible(true);
    }
}
