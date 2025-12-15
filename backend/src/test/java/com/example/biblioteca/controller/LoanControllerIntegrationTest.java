package com.example.biblioteca.controller;

import com.example.biblioteca.entity.Book;
import com.example.biblioteca.entity.Loan;
import com.example.biblioteca.entity.User;
import com.example.biblioteca.repository.BookRepository;
import com.example.biblioteca.repository.UserRepository;
import com.example.biblioteca.service.LoanService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(LoanController.class)
@org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc(addFilters = false)
@org.springframework.security.test.context.support.WithMockUser
class LoanControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private LoanService loanService;

    @MockBean
    private UserRepository userRepository;

    @MockBean
    private BookRepository bookRepository;

    @MockBean
    com.example.biblioteca.security.JwtUtil jwtUtil;

    @MockBean
    com.example.biblioteca.security.JwtFilter jwtFilter;

    @MockBean
    com.example.biblioteca.service.UserService userService;

    @Test
    void createLoan_returns201_whenSuccessful() throws Exception {
        User u = new User();
        u.setId(1L);
        Book b = new Book();
        b.setId(1L);

        when(userRepository.findById(1L)).thenReturn(Optional.of(u));
        when(bookRepository.findById(1L)).thenReturn(Optional.of(b));

        Loan loan = new Loan();
        loan.setId(10L);
        loan.setStatus(Loan.Status.ACTIVE);

        when(loanService.createLoan(any(User.class), any(Book.class), any(LocalDateTime.class))).thenReturn(loan);

        mockMvc.perform(post("/api/loans")
                        .param("userId", "1")
                        .param("bookId", "1")
                        .param("dueDateIso", LocalDateTime.now().plusDays(7).toString()))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(10));
    }

    @Test
    void createLoan_returns409_whenNoCopies() throws Exception {
        User u = new User();
        u.setId(1L);
        Book b = new Book();
        b.setId(1L);

        when(userRepository.findById(1L)).thenReturn(Optional.of(u));
        when(bookRepository.findById(1L)).thenReturn(Optional.of(b));

        when(loanService.createLoan(any(User.class), any(Book.class), any(LocalDateTime.class)))
                .thenThrow(new IllegalStateException("No copies available"));

        mockMvc.perform(post("/api/loans")
                        .param("userId", "1")
                        .param("bookId", "1")
                        .param("dueDateIso", LocalDateTime.now().plusDays(7).toString()))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$").isNotEmpty());
    }
}
