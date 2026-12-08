package model;

public class Librarian extends User {

    public Librarian(int id, String name, String login, String password) {
        super(id, name, login, password);
    }

    @Override
    public String getRole() {
        return "Библиотекарь";
    }

    @Override
    public String getRoleCode() {
        return UserFactory.LIBRARIAN;
    }

    @Override
    public int getMaxLoanLimit() {
        return 5;
    }

    public void confirmLoan(Loan loan) {
        loan.getDetails().setConfirmedBy(getName());
    }
}
