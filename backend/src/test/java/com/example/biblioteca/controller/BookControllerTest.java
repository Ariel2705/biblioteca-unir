package com.example.biblioteca.controller;

import com.example.biblioteca.entity.Book;
import com.example.biblioteca.service.BookService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import com.example.biblioteca.security.JwtUtil;
import com.example.biblioteca.security.JwtFilter;
import com.example.biblioteca.service.UserService;

import java.time.LocalDate;
import java.util.List;

import static org.mockito.Mockito.when;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;

@WebMvcTest(BookController.class)
@AutoConfigureMockMvc(addFilters = false)
class BookControllerTest {

    @Autowired
    MockMvc mvc;

    @MockBean
    BookService bookService;

    @MockBean
    JwtUtil jwtUtil;

    @MockBean
    JwtFilter jwtFilter;

    @MockBean
    UserService userService;

    @Autowired
    ObjectMapper mapper;

    @Test
    void list_returnsPage() throws Exception {
        Book b = new Book();
        b.setTitle("Mi Libro");
        when(bookService.list(PageRequest.of(0,10))).thenReturn(new PageImpl<>(List.of(b)));

        mvc.perform(get("/api/books").param("page","0").param("size","10"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Mi Libro")));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void create_requiresAdmin_andReturnsCreated() throws Exception {
        var req = new com.example.biblioteca.dto.BookRequest();
        req.setTitle("Nuevo");
        req.setIsbn("123");
        req.setTotalCopies(2);
        req.setPublicationDate(LocalDate.now());

        Book saved = new Book();
        saved.setTitle("Nuevo");
        saved.setTotalCopies(2);

        when(bookService.save(org.mockito.ArgumentMatchers.any())).thenReturn(saved);

        mvc.perform(post("/api/books")
                .contentType(MediaType.APPLICATION_JSON)
                .content(mapper.writeValueAsString(req)))
                .andExpect(status().isCreated());
    }

    @Test
    void search_delegatesToService() throws Exception {
        Book b = new Book();
        b.setTitle("SearchMe");
        when(bookService.search("q", PageRequest.of(0,10))).thenReturn(new PageImpl<>(List.of(b)));

        mvc.perform(get("/api/books/search").param("q","q").param("page","0").param("size","10"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("SearchMe")));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void update_returnsNotFound_whenMissing() throws Exception {
        var req = new com.example.biblioteca.dto.BookRequest();
        req.setTitle("X"); req.setIsbn("I"); req.setTotalCopies(1);

        when(bookService.get(99L)).thenReturn(null);

        mvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put("/api/books/99")
                .contentType(MediaType.APPLICATION_JSON)
                .content(mapper.writeValueAsString(req)))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void delete_callsService_andReturnsNoContent() throws Exception {
        doNothing().when(bookService).delete(7L);

        mvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete("/api/books/7"))
                .andExpect(status().isNoContent());

        verify(bookService).delete(7L);
    }
}
