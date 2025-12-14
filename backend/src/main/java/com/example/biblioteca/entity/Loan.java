package com.example.biblioteca.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDateTime;

@Entity
@Table(name = "loans")
@Data
public class Loan {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;

    @ManyToOne
    @JoinColumn(name = "book_id")
    private Book book;

    private LocalDateTime startDate;
    private LocalDateTime dueDate;
    private LocalDateTime returnDate;

    @Enumerated(EnumType.STRING)
    private Status status = Status.ACTIVE;

    private BigDecimal fineAmount = BigDecimal.ZERO;

    private Instant createdAt = Instant.now();
    private Instant updatedAt = Instant.now();

    public enum Status {ACTIVE, RETURNED, OVERDUE}
}
