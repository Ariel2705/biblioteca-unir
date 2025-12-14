package com.example.biblioteca.service;

import com.example.biblioteca.entity.Author;
import com.example.biblioteca.repository.AuthorRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
public class AuthorService {

    private final AuthorRepository authorRepository;

    public AuthorService(AuthorRepository authorRepository) {
        this.authorRepository = authorRepository;
    }

    public Page<Author> list(Pageable pageable) {
        return authorRepository.findAll(pageable);
    }

    public Author get(Long id) {
        return authorRepository.findById(id).orElse(null);
    }

    public Author save(Author a) {
        return authorRepository.save(a);
    }

    public void delete(Long id) {
        authorRepository.deleteById(id);
    }
}
