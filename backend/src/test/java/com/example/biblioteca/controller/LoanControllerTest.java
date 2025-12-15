package com.example.biblioteca.controller;

import com.example.biblioteca.entity.Book;
import com.example.biblioteca.entity.Loan;
import com.example.biblioteca.entity.User;
import com.example.biblioteca.service.LoanService;
import com.example.biblioteca.repository.BookRepository;
import com.example.biblioteca.repository.UserRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(LoanController.class)
@org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc(addFilters = false)
@org.springframework.security.test.context.support.WithMockUser
class LoanControllerTest {

    @Autowired
    MockMvc mvc;

    @MockBean
    LoanService loanService;

    @MockBean
    UserRepository userRepository;

    @MockBean
    BookRepository bookRepository;

    @MockBean
    com.example.biblioteca.security.JwtUtil jwtUtil;

    @MockBean
    com.example.biblioteca.security.JwtFilter jwtFilter;

    @MockBean
    com.example.biblioteca.service.UserService userService;

    @Autowired
    ObjectMapper mapper;

    @Test
    void createLoan_success_returnsCreated() throws Exception {
        User u = new User(); u.setId(10L);
        Book b = new Book(); b.setId(5L); b.setAvailableCopies(1);

        when(userRepository.findById(10L)).thenReturn(java.util.Optional.of(u));
        when(bookRepository.findById(5L)).thenReturn(java.util.Optional.of(b));

        Loan l = new Loan(); l.setId(55L);
        when(loanService.createLoan(any(), any(), any())).thenReturn(l);

        mvc.perform(post("/api/loans")
                .param("userId","10")
                .param("bookId","5")
                .param("dueDateIso", LocalDateTime.now().plusDays(7).toString())
                .contentType(MediaType.APPLICATION_FORM_URLENCODED))
                .andExpect(status().isCreated());
    }

    @Test
    void createLoan_noCopies_returnsConflict() throws Exception {
        User u = new User(); u.setId(10L);
        Book b = new Book(); b.setId(5L); b.setAvailableCopies(0);

        when(userRepository.findById(10L)).thenReturn(java.util.Optional.of(u));
        when(bookRepository.findById(5L)).thenReturn(java.util.Optional.of(b));
        when(loanService.createLoan(any(), any(), any())).thenThrow(new IllegalStateException("No copies available"));

        mvc.perform(post("/api/loans")
                .param("userId","10")
                .param("bookId","5")
                .param("dueDateIso", LocalDateTime.now().plusDays(7).toString()))
                .andExpect(status().isConflict());
    }
}
