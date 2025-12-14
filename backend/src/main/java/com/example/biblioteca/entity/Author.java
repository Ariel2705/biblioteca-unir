package com.example.biblioteca.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.Instant;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "authors")
@Data
public class Author {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String firstName;
    private String lastName;
    @Column(columnDefinition = "TEXT")
    private String bio;

    private Instant createdAt = Instant.now();
    private Instant updatedAt = Instant.now();

    @ManyToMany(mappedBy = "authors")
    private Set<Book> books = new HashSet<>();
}
