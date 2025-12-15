package com.example.biblioteca.util;

import com.example.biblioteca.config.SecurityConfig;
import com.example.biblioteca.dto.AuthRequest;
import com.example.biblioteca.dto.AuthResponse;
import com.example.biblioteca.dto.BookRequest;
import com.example.biblioteca.dto.RegisterRequest;
import com.example.biblioteca.entity.Author;
import com.example.biblioteca.entity.Book;
import com.example.biblioteca.entity.Category;
import com.example.biblioteca.entity.Loan;
import com.example.biblioteca.entity.User;
import com.example.biblioteca.exception.ApiExceptionHandler;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class PojoAndConfigTests {

    @Test
    void entity_and_dto_getters_setters_work() {
        Book b = new Book();
        b.setId(11L);
        b.setTitle("Test Book");
        b.setIsbn("ISBN-123");
        b.setTotalCopies(3);
        b.setAvailableCopies(2);
        b.setPublicationDate(LocalDate.of(2020,1,1));

        assertEquals(11L, b.getId());
        assertEquals("Test Book", b.getTitle());
        assertEquals("ISBN-123", b.getIsbn());
        assertEquals(3, b.getTotalCopies());
        assertEquals(2, b.getAvailableCopies());
        assertEquals(LocalDate.of(2020,1,1), b.getPublicationDate());

        Author a = new Author();
        a.setFirstName("Autor");
        a.setLastName("Ap");
        assertEquals("Autor", a.getFirstName());

        Category c = new Category();
        c.setName("Cat");
        assertEquals("Cat", c.getName());

        User u = new User();
        u.setId(5L);
        u.setUsername("usuario");
        u.setEmail("u@example.com");
        u.setPasswordHash("pwdhash");
        assertEquals(5L, u.getId());
        assertEquals("u@example.com", u.getEmail());

        Loan l = new Loan();
        l.setId(99L);
        l.setBook(b);
        l.setUser(u);
        l.setDueDate(LocalDateTime.now().plusDays(3));
        l.setStatus(Loan.Status.ACTIVE);
        assertEquals(99L, l.getId());
        assertEquals(Loan.Status.ACTIVE, l.getStatus());

        BookRequest br = new BookRequest();
        br.setTitle("BR");
        br.setIsbn("X");
        br.setTotalCopies(1);
        br.setPublicationDate(LocalDate.now());
        assertEquals("BR", br.getTitle());

        RegisterRequest rr = new RegisterRequest();
        rr.setEmail("r@example.com");
        rr.setPassword("pw");
        assertEquals("r@example.com", rr.getEmail());

        AuthRequest ar = new AuthRequest();
        ar.setUsername("a@a.com");
        ar.setPassword("p");
        assertEquals("a@a.com", ar.getUsername());

        AuthResponse resp = new AuthResponse("tok");
        assertEquals("tok", resp.getToken());
    }

    @Test
    void apiExceptionHandler_handlesIllegalArgument() {
        ApiExceptionHandler handler = new ApiExceptionHandler();
        ResponseEntity<?> resp = handler.handleIllegal(new IllegalArgumentException("bad"));
        assertEquals(409, resp.getStatusCodeValue());
        assertEquals("bad", resp.getBody());
    }

    @Test
    void securityConfig_passwordEncoder_isBCrypt() {
        SecurityConfig cfg = new SecurityConfig();
        var enc = cfg.passwordEncoder();
        assertTrue(enc instanceof BCryptPasswordEncoder);
        String hashed = enc.encode("secret");
        assertNotNull(hashed);
        assertTrue(enc.matches("secret", hashed));
    }
}
