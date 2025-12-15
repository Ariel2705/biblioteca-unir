package com.example.biblioteca.service;

import com.example.biblioteca.entity.Book;
import com.example.biblioteca.entity.Loan;
import com.example.biblioteca.entity.User;
import com.example.biblioteca.repository.LoanRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LoanServiceTest {

    @Mock
    private LoanRepository loanRepository;

    @Mock
    private BookService bookService;

    @InjectMocks
    private LoanService loanService;

    @Test
    void createLoan_success_reducesAvailableCopies_andSavesLoan() {
        Book book = new Book();
        book.setAvailableCopies(2);
        User user = new User();

        when(bookService.save(any(Book.class))).thenAnswer(i -> i.getArgument(0));
        when(loanRepository.save(any(Loan.class))).thenAnswer(i -> {
            Loan l = i.getArgument(0);
            l.setId(100L);
            return l;
        });

        LocalDateTime due = LocalDateTime.now().plusDays(7);
        Loan loan = loanService.createLoan(user, book, due);

        assertNotNull(loan);
        assertEquals(100L, loan.getId());
        assertEquals(1, book.getAvailableCopies());
        verify(bookService).save(book);
        verify(loanRepository).save(any(Loan.class));
    }

    @Test
    void createLoan_throwsWhenNoCopiesAvailable() {
        Book book = new Book();
        book.setAvailableCopies(0);
        User user = new User();

        LocalDateTime due = LocalDateTime.now().plusDays(7);
        assertThrows(IllegalStateException.class, () -> loanService.createLoan(user, book, due));
        verify(loanRepository, never()).save(any());
    }

    @Test
    void returnLoan_marksReturned_andIncrementsBookCopies() {
        Book b = new Book();
        b.setAvailableCopies(1);
        Loan loan = new Loan();
        loan.setId(5L);
        loan.setBook(b);
        loan.setStatus(Loan.Status.ACTIVE);

        when(loanRepository.findById(5L)).thenReturn(Optional.of(loan));
        when(loanRepository.save(any(Loan.class))).thenAnswer(i -> i.getArgument(0));
        when(bookService.save(any(Book.class))).thenAnswer(i -> i.getArgument(0));

        Loan returned = loanService.returnLoan(5L);

        assertEquals(Loan.Status.RETURNED, returned.getStatus());
        assertEquals(2, b.getAvailableCopies());
        verify(bookService).save(b);
        verify(loanRepository).save(any(Loan.class));
    }
}
