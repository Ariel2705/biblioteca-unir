package com.example.biblioteca.controller;

import com.example.biblioteca.entity.Book;
import com.example.biblioteca.service.BookService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;

@RestController
@RequestMapping("/api/books")
public class BookController {

    private final BookService bookService;
    private static final Logger logger = LoggerFactory.getLogger(BookController.class);

    public BookController(BookService bookService) {
        this.bookService = bookService;
    }

    @GetMapping
    public Page<Book> list(@RequestParam(defaultValue = "0") int page,
                           @RequestParam(defaultValue = "10") int size) {
        Pageable p = PageRequest.of(page, size);
        return bookService.list(p);
    }

    @GetMapping("/search")
    public Page<Book> search(@RequestParam String q, @RequestParam(defaultValue = "0") int page,
                             @RequestParam(defaultValue = "10") int size) {
        Pageable p = PageRequest.of(page, size);
        return bookService.search(q, p);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Book> get(@PathVariable Long id) { return ResponseEntity.ofNullable(bookService.get(id)); }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Book> create(@Valid @RequestBody com.example.biblioteca.dto.BookRequest req) {
        Book b = new Book();
        b.setTitle(req.getTitle());
        b.setIsbn(req.getIsbn());
        b.setDescription(req.getDescription());
        b.setPublisher(req.getPublisher());
        b.setPublicationDate(req.getPublicationDate());
        b.setTotalCopies(req.getTotalCopies());
        b.setAvailableCopies(req.getTotalCopies());
        return ResponseEntity.status(201).body(bookService.save(b));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Book> update(@PathVariable Long id, @Valid @RequestBody com.example.biblioteca.dto.BookRequest input) {
        Book b = bookService.get(id);
        if (b == null) return ResponseEntity.notFound().build();
        b.setTitle(input.getTitle());
        b.setIsbn(input.getIsbn());
        b.setDescription(input.getDescription());
        b.setPublisher(input.getPublisher());
        b.setPublicationDate(input.getPublicationDate());
        b.setTotalCopies(input.getTotalCopies());
        if (b.getAvailableCopies() == null) b.setAvailableCopies(input.getTotalCopies());
        return ResponseEntity.ok(bookService.save(b));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable Long id, Authentication auth) {
        logger.info("Delete requested by auth={} for bookId={}", auth, id);
        bookService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/cover")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> uploadCover(@PathVariable Long id, @RequestParam("file") MultipartFile file) throws IOException {
        Book b = bookService.get(id);
        if (b == null) return ResponseEntity.notFound().build();
        File dir = new File("uploads");
        if (!dir.exists()) dir.mkdirs();
        File dest = new File(dir, file.getOriginalFilename());
        file.transferTo(dest);
        b.setCoverUrl("/uploads/" + file.getOriginalFilename());
        bookService.save(b);
        return ResponseEntity.ok().build();
    }
}
