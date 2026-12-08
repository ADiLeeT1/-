package ui;

import model.Author;
import model.Book;

import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import java.awt.Component;
import java.awt.GridLayout;
import java.util.List;

public class BookForm {
    private JTextField titleField = new JTextField(20);
    private JTextField genreField = new JTextField(20);
    private JComboBox<Author> authorBox = new JComboBox<>();
    private JCheckBox availableBox = new JCheckBox("Доступна для выдачи", true);
    private JPanel panel = new JPanel(new GridLayout(0, 2, 6, 6));

    public BookForm(List<Author> authors, Book book) {
        for (Author author : authors) {
            authorBox.addItem(author);
        }
        panel.add(new JLabel("Название:"));
        panel.add(titleField);
        panel.add(new JLabel("Жанр:"));
        panel.add(genreField);
        panel.add(new JLabel("Автор:"));
        panel.add(authorBox);
        if (book != null) {
            fillFrom(book, authors);
            panel.add(new JLabel("Доступность:"));
            panel.add(availableBox);
        }
    }

    public boolean showDialog(Component parent, String title) {
        int answer = JOptionPane.showConfirmDialog(parent, panel, title,
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        return answer == JOptionPane.OK_OPTION;
    }

    public String getTitleText() {
        return titleField.getText();
    }

    public String getGenre() {
        return genreField.getText();
    }

    public Author getAuthor() {
        return (Author) authorBox.getSelectedItem();
    }

    public boolean isAvailableChecked() {
        return availableBox.isSelected();
    }

    private void fillFrom(Book book, List<Author> authors) {
        titleField.setText(book.getTitle());
        genreField.setText(book.getGenre());
        availableBox.setSelected(book.isAvailable());
        for (int i = 0; i < authors.size(); i++) {
            if (authors.get(i).getId() == book.getAuthor().getId()) {
                authorBox.setSelectedIndex(i);
            }
        }
    }
}
