package ui;

import exception.LibraryException;
import model.Loan;
import model.User;
import service.LoanService;

import javax.swing.JButton;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class LoansPanel extends JPanel {
    private User user;
    private LoanService loanService;

    private DefaultTableModel tableModel = new DefaultTableModel(
            new String[]{"ID выдачи", "Книга", "Дата выдачи", "Вернуть до", "Подтвердил(а)", "Статус"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private JTable table = new JTable(tableModel);

    public LoansPanel(User user, LoanService loanService) {
        this.user = user;
        this.loanService = loanService;

        JButton returnButton = new JButton("Return Book");
        returnButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                returnBook();
            }
        });

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        buttons.add(returnButton);

        setLayout(new BorderLayout(5, 5));
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(buttons, BorderLayout.SOUTH);
    }

    public void refresh() {
        try {
            tableModel.setRowCount(0);
            for (Loan loan : loanService.getUserLoans(user)) {
                tableModel.addRow(new Object[]{loan.getId(), loan.getBook().getTitle(),
                        loan.getDetails().getIssueDate(), loan.getDetails().getDueDate(),
                        loan.getDetails().getConfirmedBy(), statusText(loan)});
            }
        } catch (LibraryException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Ошибка", JOptionPane.ERROR_MESSAGE);
        }
    }

    private String statusText(Loan loan) {
        if (loan.isOverdue()) {
            return "ACTIVE (просрочена)";
        }
        return loan.getDetails().getStatus();
    }

    private void returnBook() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Сначала выберите выдачу в таблице");
            return;
        }
        int loanId = (Integer) tableModel.getValueAt(row, 0);
        try {
            loanService.returnBook(user, loanId);
            JOptionPane.showMessageDialog(this, "Книга возвращена");
            refresh();
        } catch (LibraryException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Ошибка", JOptionPane.ERROR_MESSAGE);
        }
    }
}
