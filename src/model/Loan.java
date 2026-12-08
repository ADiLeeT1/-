package model;

import java.time.LocalDate;

public class Loan {
    public static final String ACTIVE = "ACTIVE";
    public static final String RETURNED = "RETURNED";
    public static final int LOAN_DAYS = 14;

    private int id;
    private User user;
    private Book book;
    private LoanDetails details;

    public Loan(int id, User user, Book book) {
        this.id = id;
        this.user = user;
        this.book = book;
        this.details = new LoanDetails(LocalDate.now(), LocalDate.now().plusDays(LOAN_DAYS));
    }

    public Loan(int id, User user, Book book, LocalDate issueDate, LocalDate dueDate,
                String confirmedBy, String status) {
        this.id = id;
        this.user = user;
        this.book = book;
        this.details = new LoanDetails(issueDate, dueDate, confirmedBy, status);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public User getUser() {
        return user;
    }

    public Book getBook() {
        return book;
    }

    public LoanDetails getDetails() {
        return details;
    }

    public boolean isActive() {
        return ACTIVE.equals(details.getStatus());
    }

    public boolean isOverdue() {
        return isActive() && details.getDueDate().isBefore(LocalDate.now());
    }

    @Override
    public String toString() {
        return "Выдача #" + id + ": «" + book.getTitle() + "»"
                + " | выдана: " + details.getIssueDate()
                + " | вернуть до: " + details.getDueDate()
                + " | подтвердил: " + details.getConfirmedBy()
                + " | статус: " + details.getStatus();
    }
}
