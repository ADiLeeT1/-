package ui;

import exception.LibraryException;
import model.User;
import model.UserFactory;
import service.AuthService;
import service.BookService;
import service.LoanService;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class LoginFrame extends JFrame {
    private AuthService authService;
    private BookService bookService;
    private LoanService loanService;

    private JTextField loginField = new JTextField(15);
    private JPasswordField passwordField = new JPasswordField(15);
    private JComboBox<String> roleBox = new JComboBox<>(new String[]{"Student", "Librarian"});

    public LoginFrame(AuthService authService, BookService bookService, LoanService loanService) {
        super("Библиотека — вход");
        this.authService = authService;
        this.bookService = bookService;
        this.loanService = loanService;

        JButton loginButton = new JButton("Login");
        JButton registerButton = new JButton("Register");
        loginButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                login();
            }
        });
        registerButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                register();
            }
        });

        JPanel panel = new JPanel(new GridLayout(4, 2, 8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        panel.add(new JLabel("Login:"));
        panel.add(loginField);
        panel.add(new JLabel("Password:"));
        panel.add(passwordField);
        panel.add(new JLabel("Роль (для Register):"));
        panel.add(roleBox);
        panel.add(registerButton);
        panel.add(loginButton);

        add(panel);
        getRootPane().setDefaultButton(loginButton);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        pack();
        setLocationRelativeTo(null);
    }

    private void login() {
        try {
            User user = authService.login(loginField.getText().trim(), getPassword());
            MainFrame mainFrame = new MainFrame(user, authService, bookService, loanService);
            mainFrame.setVisible(true);
            dispose();
        } catch (LibraryException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Ошибка", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void register() {
        String login = loginField.getText().trim();
        String role = roleBox.getSelectedIndex() == 0 ? UserFactory.STUDENT : UserFactory.LIBRARIAN;
        try {
            authService.register(login, login, getPassword(), role);
            JOptionPane.showMessageDialog(this, "Пользователь «" + login + "» зарегистрирован. Теперь нажмите Login.");
        } catch (LibraryException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Ошибка", JOptionPane.ERROR_MESSAGE);
        }
    }

    private String getPassword() {
        return new String(passwordField.getPassword());
    }
}
