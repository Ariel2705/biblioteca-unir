package com.example.biblioteca.service;

import com.example.biblioteca.entity.Book;
import com.example.biblioteca.repository.BookRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
public class BookService {

    private final BookRepository bookRepository;

    public BookService(BookRepository bookRepository) {
        this.bookRepository = bookRepository;
    }

    public Page<Book> list(Pageable pageable) {
        return bookRepository.findAll(pageable);
    }

    public Page<Book> search(String q, Pageable pageable) {
        return bookRepository.search(q, pageable);
    }

    public Book get(Long id) {
        return bookRepository.findById(id).orElse(null);
    }

    public Book save(Book b) {
        if (b.getAvailableCopies() == null) b.setAvailableCopies(b.getTotalCopies());
        return bookRepository.save(b);
    }

    public void delete(Long id) {
        bookRepository.deleteById(id);
    }
}
