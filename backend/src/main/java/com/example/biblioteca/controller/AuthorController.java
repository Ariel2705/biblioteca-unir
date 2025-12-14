package com.example.biblioteca.controller;

import com.example.biblioteca.entity.Author;
import com.example.biblioteca.service.AuthorService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/authors")
public class AuthorController {

    private final AuthorService authorService;

    public AuthorController(AuthorService authorService) {
        this.authorService = authorService;
    }

    @GetMapping
    public Page<Author> list(@RequestParam(defaultValue = "0") int page,
                             @RequestParam(defaultValue = "10") int size) {
        Pageable p = PageRequest.of(page, size);
        return authorService.list(p);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Author> get(@PathVariable Long id) {
        return ResponseEntity.ofNullable(authorService.get(id));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Author> create(@RequestBody Author a) {
        return ResponseEntity.status(201).body(authorService.save(a));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Author> update(@PathVariable Long id, @RequestBody Author input) {
        Author a = authorService.get(id);
        if (a == null) return ResponseEntity.notFound().build();
        a.setFirstName(input.getFirstName());
        a.setLastName(input.getLastName());
        a.setBio(input.getBio());
        return ResponseEntity.ok(authorService.save(a));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        authorService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
