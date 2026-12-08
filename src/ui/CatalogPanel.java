package ui;

import exception.LibraryException;
import model.Book;
import model.Librarian;
import model.Loan;
import model.User;
import service.BookService;
import service.LoanService;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

public class CatalogPanel extends JPanel {
    private static final String ALL_GENRES = "Все жанры";

    private User user;
    private Librarian librarian;
    private BookService bookService;
    private LoanService loanService;

    private JTextField searchField = new JTextField(15);
    private JComboBox<String> genreBox = new JComboBox<>();
    private boolean fillingGenres = false;
    private DefaultTableModel tableModel = new DefaultTableModel(
            new String[]{"ID", "Название", "Автор", "Жанр", "Статус"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private JTable table = new JTable(tableModel);

    public CatalogPanel(User user, Librarian librarian, BookService bookService, LoanService loanService) {
        this.user = user;
        this.librarian = librarian;
        this.bookService = bookService;
        this.loanService = loanService;

        JButton borrowButton = new JButton("Borrow Book");
        JButton addButton = new JButton("Add Book");
        JButton editButton = new JButton("Edit Book");
        JButton deleteButton = new JButton("Delete Book");
        JButton refreshButton = new JButton("Refresh");

        borrowButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                borrowBook();
            }
        });
        addButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                addBook();
            }
        });
        editButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                editBook();
            }
        });
        deleteButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                deleteBook();
            }
        });
        ActionListener refreshListener = new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (!fillingGenres) {
                    refresh();
                }
            }
        };
        refreshButton.addActionListener(refreshListener);
        searchField.addActionListener(refreshListener);
        genreBox.addActionListener(refreshListener);

        boolean isLibrarian = user instanceof Librarian;
        addButton.setEnabled(isLibrarian);
        editButton.setEnabled(isLibrarian);
        deleteButton.setEnabled(isLibrarian);

        JPanel filters = new JPanel(new FlowLayout(FlowLayout.LEFT));
        filters.add(new JLabel("Поиск по названию:"));
        filters.add(searchField);
        filters.add(new JLabel("Жанр:"));
        filters.add(genreBox);
        filters.add(refreshButton);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        buttons.add(borrowButton);
        buttons.add(addButton);
        buttons.add(editButton);
        buttons.add(deleteButton);

        setLayout(new BorderLayout(5, 5));
        add(filters, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(buttons, BorderLayout.SOUTH);
    }

    public void refresh() {
        fillGenres();
        String genre = (String) genreBox.getSelectedItem();
        if (ALL_GENRES.equals(genre)) {
            genre = null;
        }
        List<Book> books = bookService.findBooks(searchField.getText(), genre);
        tableModel.setRowCount(0);
        for (Book book : books) {
            tableModel.addRow(new Object[]{book.getId(), book.getTitle(), book.getAuthor().getName(),
                    book.getGenre(), book.isAvailable() ? "Доступна" : "Выдана"});
        }
    }

    private void fillGenres() {
        fillingGenres = true;
        Object selected = genreBox.getSelectedItem();
        genreBox.removeAllItems();
        genreBox.addItem(ALL_GENRES);
        for (String genre : bookService.getGenres()) {
            genreBox.addItem(genre);
        }
        if (selected != null) {
            genreBox.setSelectedItem(selected);
        }
        fillingGenres = false;
    }

    private void borrowBook() {
        int bookId = getSelectedBookId();
        if (bookId == -1) {
            return;
        }
        try {
            Book book = bookService.findById(bookId);
            Loan loan = loanService.borrowBook(user, book, librarian);
            JOptionPane.showMessageDialog(this, "Книга «" + book.getTitle() + "» выдана.\nВернуть до: "
                    + loan.getDetails().getDueDate() + "\nПодтвердил(а): " + loan.getDetails().getConfirmedBy());
            refresh();
        } catch (LibraryException e) {
            showError(e);
        }
    }

    private void addBook() {
        try {
            BookForm form = new BookForm(bookService.getAuthors(), null);
            if (form.showDialog(this, "Add Book")) {
                bookService.addBook(form.getTitleText(), form.getGenre(), form.getAuthor());
                refresh();
            }
        } catch (LibraryException e) {
            showError(e);
        }
    }

    private void editBook() {
        int bookId = getSelectedBookId();
        if (bookId == -1) {
            return;
        }
        try {
            Book book = bookService.findById(bookId);
            BookForm form = new BookForm(bookService.getAuthors(), book);
            if (form.showDialog(this, "Edit Book")) {
                bookService.updateBook(bookId, form.getTitleText(), form.getGenre(), form.getAuthor(),
                        form.isAvailableChecked());
                refresh();
            }
        } catch (LibraryException e) {
            showError(e);
        }
    }

    private void deleteBook() {
        int bookId = getSelectedBookId();
        if (bookId == -1) {
            return;
        }
        int answer = JOptionPane.showConfirmDialog(this, "Удалить книгу с ID " + bookId + "?",
                "Delete Book", JOptionPane.YES_NO_OPTION);
        if (answer != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            bookService.deleteBook(bookId);
            refresh();
        } catch (LibraryException e) {
            showError(e);
        }
    }

    private int getSelectedBookId() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Сначала выберите книгу в таблице");
            return -1;
        }
        return (Integer) tableModel.getValueAt(row, 0);
    }

    private void showError(LibraryException e) {
        JOptionPane.showMessageDialog(this, e.getMessage(), "Ошибка", JOptionPane.ERROR_MESSAGE);
    }
}
