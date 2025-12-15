package com.example.biblioteca.controller;

import com.example.biblioteca.entity.Book;
import com.example.biblioteca.service.BookService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(BookController.class)
@org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc(addFilters = false)
@org.springframework.security.test.context.support.WithMockUser
class BookControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private BookService bookService;

    @MockBean
    com.example.biblioteca.security.JwtUtil jwtUtil;

    @MockBean
    com.example.biblioteca.security.JwtFilter jwtFilter;

    @MockBean
    com.example.biblioteca.service.UserService userService;

    @Test
    void getCatalog_returnsPageWithBooks() throws Exception {
        Book b = new Book();
        b.setId(1L);
        b.setTitle("Clean Code");

        when(bookService.list(any(PageRequest.class))).thenReturn(new PageImpl<>(List.of(b)));

        mockMvc.perform(get("/api/books"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].title").value("Clean Code"));
    }

    @Test
    void getBook_byId_returnsBook() throws Exception {
        Book b = new Book();
        b.setId(1L);
        b.setTitle("Clean Code");

        when(bookService.get(1L)).thenReturn(b);

        mockMvc.perform(get("/api/books/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Clean Code"));
    }
}
