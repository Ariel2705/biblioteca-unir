package com.example.biblioteca.service;

import com.example.biblioteca.entity.Book;
import com.example.biblioteca.repository.BookRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BookServiceTest {

    @Mock
    private BookRepository bookRepository;

    @InjectMocks
    private BookService bookService;

    @Test
    void save_setsAvailableCopies_whenNull() {
        Book b = new Book();
        b.setTotalCopies(5);
        b.setAvailableCopies(null);

        when(bookRepository.save(any(Book.class))).thenAnswer(i -> i.getArgument(0));

        Book saved = bookService.save(b);

        assertNotNull(saved.getAvailableCopies());
        assertEquals(5, saved.getAvailableCopies());
        verify(bookRepository).save(saved);
    }

    @Test
    void list_delegatesToRepository() {
        Pageable p = PageRequest.of(0, 10);
        Page<Book> page = new PageImpl<>(List.of(new Book()));
        when(bookRepository.findAll(p)).thenReturn(page);

        Page<Book> res = bookService.list(p);

        assertSame(page, res);
        verify(bookRepository).findAll(p);
    }

    @Test
    void delete_callsRepositoryDeleteById() {
        doNothing().when(bookRepository).deleteById(1L);

        bookService.delete(1L);

        verify(bookRepository).deleteById(1L);
    }
}
