package com.example.biblioteca.controller;

import com.example.biblioteca.entity.Book;
import com.example.biblioteca.entity.Loan;
import com.example.biblioteca.repository.BookRepository;
import com.example.biblioteca.repository.LoanRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final LoanRepository loanRepository;
    private final BookRepository bookRepository;

    public AdminController(LoanRepository loanRepository, BookRepository bookRepository) {
        this.loanRepository = loanRepository;
        this.bookRepository = bookRepository;
    }

    @GetMapping("/stats")
    public Map<String, Object> stats() {
        Map<String, Object> m = new HashMap<>();
        long active = loanRepository.findAll().stream().filter(l -> l.getStatus() == Loan.Status.ACTIVE).count();
        m.put("activeLoans", active);
        List<Book> top = bookRepository.findAll().stream().limit(10).toList();
        m.put("topBooks", top);
        return m;
    }
}
