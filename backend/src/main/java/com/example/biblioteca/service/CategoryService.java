package com.example.biblioteca.service;

import com.example.biblioteca.entity.Category;
import com.example.biblioteca.repository.CategoryRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
public class CategoryService {

    private final CategoryRepository categoryRepository;

    public CategoryService(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    public Page<Category> list(Pageable pageable) {
        return categoryRepository.findAll(pageable);
    }

    public Category get(Long id) {
        return categoryRepository.findById(id).orElse(null);
    }

    public Category save(Category c) {
        return categoryRepository.save(c);
    }

    public void delete(Long id) {
        categoryRepository.deleteById(id);
    }
}
