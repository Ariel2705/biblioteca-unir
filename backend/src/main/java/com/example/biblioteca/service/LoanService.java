package com.example.biblioteca.service;

import com.example.biblioteca.entity.Book;
import com.example.biblioteca.entity.Loan;
import com.example.biblioteca.entity.User;
import com.example.biblioteca.repository.LoanRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class LoanService {

    private final LoanRepository loanRepository;
    private final BookService bookService;

    public LoanService(LoanRepository loanRepository, BookService bookService) {
        this.loanRepository = loanRepository;
        this.bookService = bookService;
    }

    @Transactional
    public Loan createLoan(User user, Book book, LocalDateTime dueDate) {
        if (book.getAvailableCopies() == null || book.getAvailableCopies() <= 0) {
            throw new IllegalStateException("No copies available");
        }
        book.setAvailableCopies(book.getAvailableCopies() - 1);
        bookService.save(book);

        Loan loan = new Loan();
        loan.setUser(user);
        loan.setBook(book);
        loan.setStartDate(LocalDateTime.now());
        loan.setDueDate(dueDate);
        loan.setStatus(Loan.Status.ACTIVE);
        return loanRepository.save(loan);
    }

    public Page<Loan> list(Pageable pageable) {
        return loanRepository.findAll(pageable);
    }

    public Loan get(Long id) { return loanRepository.findById(id).orElse(null); }

    public Page<Loan> listByUser(User user, Pageable pageable) { return loanRepository.findByUser(user, pageable); }

    @Transactional
    public Loan returnLoan(Long id) {
        Loan loan = loanRepository.findById(id).orElseThrow();
        if (loan.getStatus() == Loan.Status.RETURNED) return loan;
        loan.setReturnDate(LocalDateTime.now());
        loan.setStatus(Loan.Status.RETURNED);
        Book book = loan.getBook();
        book.setAvailableCopies(book.getAvailableCopies() + 1);
        bookService.save(book);
        return loanRepository.save(loan);
    }

    @Transactional
    public Loan extendLoan(Long id, LocalDateTime newDueDate) {
        Loan loan = loanRepository.findById(id).orElseThrow();
        loan.setDueDate(newDueDate);
        return loanRepository.save(loan);
    }
}
