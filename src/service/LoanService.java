package service;

import exception.LibraryException;
import model.Book;
import model.Librarian;
import model.Loan;
import model.User;
import repository.LoanRepository;

import java.util.List;

public class LoanService {
    private LoanRepository loanRepository;
    private BookService bookService;

    public LoanService(LoanRepository loanRepository, BookService bookService) {
        this.loanRepository = loanRepository;
        this.bookService = bookService;
    }

    public synchronized Loan borrowBook(User user, Book book, Librarian librarian) throws LibraryException {
        if (!book.isAvailable()) {
            throw new LibraryException("Книга «" + book.getTitle() + "» уже выдана");
        }
        if (countActiveLoans(user) >= user.getMaxLoanLimit()) {
            throw new LibraryException("Превышен лимит: не больше " + user.getMaxLoanLimit() + " книг одновременно");
        }
        Loan loan = new Loan(0, user, book);
        librarian.confirmLoan(loan);
        loanRepository.save(loan);
        bookService.setAvailable(book.getId(), false);
        return loan;
    }

    public synchronized void returnBook(User user, int loanId) throws LibraryException {
        for (Loan loan : loanRepository.findByUser(user)) {
            if (loan.getId() == loanId && loan.isActive()) {
                loan.getDetails().setStatus(Loan.RETURNED);
                loanRepository.update(loan);
                bookService.setAvailable(loan.getBook().getId(), true);
                return;
            }
        }
        throw new LibraryException("Активная выдача с ID " + loanId + " не найдена");
    }

    public synchronized List<Loan> getUserLoans(User user) throws LibraryException {
        return loanRepository.findByUser(user);
    }

    public synchronized List<Loan> getAllLoans() throws LibraryException {
        return loanRepository.findAll();
    }

    public synchronized int countActiveLoans() throws LibraryException {
        int count = 0;
        for (Loan loan : loanRepository.findAll()) {
            if (loan.isActive()) {
                count++;
            }
        }
        return count;
    }

    public synchronized int countOverdueLoans() throws LibraryException {
        int count = 0;
        for (Loan loan : loanRepository.findAll()) {
            if (loan.isOverdue()) {
                count++;
            }
        }
        return count;
    }

    private int countActiveLoans(User user) throws LibraryException {
        List<Loan> loans = loanRepository.findByUser(user);
        int count = 0;
        for (int i = 0; i < loans.size(); i++) {
            if (loans.get(i).isActive()) {
                count++;
            }
        }
        return count;
    }
}
