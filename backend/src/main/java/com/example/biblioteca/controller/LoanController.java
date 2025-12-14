package com.example.biblioteca.controller;

import com.example.biblioteca.entity.Book;
import com.example.biblioteca.entity.Loan;
import com.example.biblioteca.entity.User;
import com.example.biblioteca.repository.BookRepository;
import com.example.biblioteca.repository.UserRepository;
import com.example.biblioteca.service.LoanService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/loans")
public class LoanController {

    private final LoanService loanService;
    private final UserRepository userRepository;
    private final BookRepository bookRepository;

    public LoanController(LoanService loanService, UserRepository userRepository, BookRepository bookRepository) {
        this.loanService = loanService;
        this.userRepository = userRepository;
        this.bookRepository = bookRepository;
    }

    @PostMapping
    public ResponseEntity<?> create(@RequestParam Long userId, @RequestParam Long bookId, @RequestParam String dueDateIso) {
        if (userId == null || bookId == null || dueDateIso == null || dueDateIso.isBlank()) {
            return ResponseEntity.badRequest().body("userId, bookId and dueDateIso are required");
        }
        User u = userRepository.findById(userId).orElse(null);
        Book b = bookRepository.findById(bookId).orElse(null);
        if (u == null || b == null) return ResponseEntity.badRequest().body("user or book not found");
        LocalDateTime due;
        try {
            due = LocalDateTime.parse(dueDateIso);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("invalid dueDateIso format");
        }
        try {
            Loan loan = loanService.createLoan(u, b, due);
            return ResponseEntity.status(201).body(loan);
        } catch (IllegalStateException ex) {
            return ResponseEntity.status(409).body(ex.getMessage());
        }
    }

    @GetMapping
    public Page<Loan> list(@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "10") int size) {
        Pageable p = PageRequest.of(page, size);
        return loanService.list(p);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Loan> get(@PathVariable Long id) { return ResponseEntity.ofNullable(loanService.get(id)); }

    @GetMapping("/user/{userId}")
    public Page<Loan> listByUser(@PathVariable Long userId, @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "10") int size) {
        Pageable p = PageRequest.of(page, size);
        User u = userRepository.findById(userId).orElse(null);
        if (u == null) return Page.empty();
        return loanService.listByUser(u, p);
    }


    @PutMapping("/{id}/return")
    public ResponseEntity<?> returnLoan(@PathVariable Long id) {
        try {
            Loan l = loanService.returnLoan(id);
            return ResponseEntity.ok(l);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PatchMapping("/{id}/extend")
    public ResponseEntity<?> extend(@PathVariable Long id, @RequestParam String newDueDateIso) {
        LocalDateTime newDue = LocalDateTime.parse(newDueDateIso);
        try {
            Loan l = loanService.extendLoan(id, newDue);
            return ResponseEntity.ok(l);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
}
