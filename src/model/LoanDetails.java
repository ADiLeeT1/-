package model;

import java.time.LocalDate;

public class LoanDetails {
    private LocalDate issueDate;
    private LocalDate dueDate;
    private String confirmedBy;
    private String status;

    public LoanDetails(LocalDate issueDate, LocalDate dueDate) {
        this(issueDate, dueDate, "-", Loan.ACTIVE);
    }

    public LoanDetails(LocalDate issueDate, LocalDate dueDate, String confirmedBy, String status) {
        this.issueDate = issueDate;
        this.dueDate = dueDate;
        this.confirmedBy = confirmedBy;
        this.status = status;
    }

    public LocalDate getIssueDate() {
        return issueDate;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public String getConfirmedBy() {
        return confirmedBy;
    }

    public void setConfirmedBy(String confirmedBy) {
        this.confirmedBy = confirmedBy;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
