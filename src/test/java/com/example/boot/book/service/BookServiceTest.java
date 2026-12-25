package com.example.boot.book.service;

import com.example.boot.author.entity.Author;
import com.example.boot.author.repository.AuthorRepository;
import com.example.boot.book.dto.BookDTO;
import com.example.boot.book.entity.Book;
import com.example.boot.book.mapper.BookMapper;
import com.example.boot.book.repository.BookRepository;
import com.example.boot.exeption.ApiException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mapstruct.factory.Mappers;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BookServiceTest {

    @Mock
    private BookRepository bookRepository;

    @Mock
    private AuthorRepository authorRepository;

    private BookService bookService;

    @BeforeEach
    void setUp() {
        bookService = new BookService(bookRepository, authorRepository, Mappers.getMapper(BookMapper.class));
    }

    @Test
    void listMapsBooksToDtos() {
        var book = new Book();
        book.setId(5L);
        book.setTitle("Clean Code");
        when(bookRepository.findAll()).thenReturn(List.of(book));

        var result = bookService.list();

        assertEquals(1, result.size());
        assertEquals(5L, result.getFirst().getId());
        assertEquals("Clean Code", result.getFirst().getTitle());
    }

    @Test
    void createAssociatesBookWithAuthorAndSavesIt() {
        var author = new Author();
        author.setName("Ada Lovelace");
        var dto = new BookDTO();
        dto.setTitle("Analytical Engine");
        when(authorRepository.findById(3L)).thenReturn(Optional.of(author));

        bookService.createByAuthorId(3L, dto);

        var captor = org.mockito.ArgumentCaptor.forClass(Book.class);
        verify(bookRepository).save(captor.capture());
        assertSame(author, captor.getValue().getAuthor());
        assertTrue(author.getBooks().contains(captor.getValue()));
        assertEquals("Analytical Engine", captor.getValue().getTitle());
    }

    @Test
    void createForMissingAuthorThrowsNotFound() {
        when(authorRepository.findById(3L)).thenReturn(Optional.empty());

        assertThrows(ApiException.class, () -> bookService.createByAuthorId(3L, new BookDTO()));
        verify(bookRepository, never()).save(any());
    }

    @Test
    void getByIdMapsFoundBook() {
        var book = new Book();
        book.setId(5L);
        book.setTitle("Clean Code");
        when(bookRepository.findById(5L)).thenReturn(Optional.of(book));

        var result = bookService.getById(5L);

        assertEquals(5L, result.getId());
        assertEquals("Clean Code", result.getTitle());
    }

    @Test
    void getMissingBookThrowsNotFound() {
        when(bookRepository.findById(5L)).thenReturn(Optional.empty());

        assertThrows(ApiException.class, () -> bookService.getById(5L));
    }

    @Test
    void deleteRemovesFoundBook() {
        var book = new Book();
        when(bookRepository.findById(5L)).thenReturn(Optional.of(book));

        bookService.deleteById(5L);

        verify(bookRepository).delete(book);
    }

    @Test
    void deleteMissingBookThrowsNotFound() {
        when(bookRepository.findById(5L)).thenReturn(Optional.empty());

        assertThrows(ApiException.class, () -> bookService.deleteById(5L));
        verify(bookRepository, never()).delete(any());
    }
}

