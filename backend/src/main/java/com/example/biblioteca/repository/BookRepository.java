package com.example.biblioteca.repository;

import com.example.biblioteca.entity.Book;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface BookRepository extends JpaRepository<Book, Long> {
    @Query("SELECT b FROM Book b WHERE lower(b.title) LIKE lower(concat('%', :q, '%')) OR lower(b.isbn) LIKE lower(concat('%', :q, '%'))")
    Page<Book> search(@Param("q") String q, Pageable pageable);
}
