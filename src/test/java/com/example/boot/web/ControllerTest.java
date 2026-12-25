package com.example.boot.web;

import com.example.boot.author.controller.AuthorController;
import com.example.boot.author.dto.AuthorDTO;
import com.example.boot.author.service.AuthorService;
import com.example.boot.book.controller.BookController;
import com.example.boot.book.dto.BookDTO;
import com.example.boot.book.service.BookService;
import com.example.boot.exeption.ApiException;
import com.example.boot.exeption.ApiExceptionHandler;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;

import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class ControllerTest {

    @Mock
    private AuthorService authorService;

    @Mock
    private BookService bookService;

    private MockMvc mockMvc;
    private LocalValidatorFactoryBean validator;

    @BeforeEach
    void setUp() {
        validator = new LocalValidatorFactoryBean();
        validator.afterPropertiesSet();
        mockMvc = MockMvcBuilders.standaloneSetup(
                        new AuthorController(authorService, bookService), new BookController(bookService))
                .setControllerAdvice(new ApiExceptionHandler())
                .setValidator(validator)
                .build();
    }

    @AfterEach
    void tearDown() {
        validator.close();
    }

    @Test
    void listAuthorsReturnsDtos() throws Exception {
        var author = new AuthorDTO();
        author.setId(4L);
        author.setName("Ada");
        when(authorService.list()).thenReturn(List.of(author));

        mockMvc.perform(get("/authors"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(4))
                .andExpect(jsonPath("$[0].name").value("Ada"));
    }

    @Test
    void createAuthorAcceptsValidRequest() throws Exception {
        mockMvc.perform(post("/authors").contentType("application/json")
                        .content("{\"name\":\"Ada Lovelace\"}"))
                .andExpect(status().isCreated());

        verify(authorService).create(argThat(dto -> "Ada Lovelace".equals(dto.getName())));
    }

    @Test
    void createAuthorRejectsInvalidRequest() throws Exception {
        mockMvc.perform(post("/authors").contentType("application/json")
                        .content("{\"name\":\"  \"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("NOT_VALID"));

        verifyNoInteractions(authorService);
    }

    @Test
    void deleteAuthorReturnsNoContent() throws Exception {
        mockMvc.perform(delete("/authors/4"))
                .andExpect(status().isNoContent());

        verify(authorService).deleteByAuthorId(4L);
    }

    @Test
    void createBookForAuthorAcceptsValidRequest() throws Exception {
        mockMvc.perform(post("/authors/4/books").contentType("application/json")
                        .content("{\"title\":\"Clean Code\"}"))
                .andExpect(status().isCreated());

        verify(bookService).createByAuthorId(eq(4L), argThat(dto -> "Clean Code".equals(dto.getTitle())));
    }

    @Test
    void createBookForAuthorRejectsInvalidRequest() throws Exception {
        mockMvc.perform(post("/authors/4/books").contentType("application/json")
                        .content("{\"title\":\"x\"}"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(bookService);
    }

    @Test
    void listBooksReturnsDtos() throws Exception {
        var book = new BookDTO();
        book.setId(8L);
        book.setTitle("Clean Code");
        when(bookService.list()).thenReturn(List.of(book));

        mockMvc.perform(get("/books"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(8))
                .andExpect(jsonPath("$[0].title").value("Clean Code"));
    }

    @Test
    void getBookReturnsDto() throws Exception {
        var book = new BookDTO();
        book.setId(8L);
        book.setTitle("Clean Code");
        when(bookService.getById(8L)).thenReturn(book);

        mockMvc.perform(get("/books/8"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Clean Code"));
    }

    @Test
    void getMissingBookMapsApiExceptionToNotFound() throws Exception {
        when(bookService.getById(8L)).thenThrow(ApiException.notFound());

        mockMvc.perform(get("/books/8"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("NOT_FOUND"));
    }

    @Test
    void deleteBookReturnsNoContent() throws Exception {
        mockMvc.perform(delete("/books/8"))
                .andExpect(status().isNoContent());

        verify(bookService).deleteById(8L);
    }
}

