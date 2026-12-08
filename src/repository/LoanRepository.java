package repository;

import exception.LibraryException;
import model.Loan;
import model.User;

import java.util.List;

public interface LoanRepository {

    List<Loan> findAll() throws LibraryException;

    List<Loan> findByUser(User user) throws LibraryException;

    void save(Loan loan) throws LibraryException;

    void update(Loan loan) throws LibraryException;
}
