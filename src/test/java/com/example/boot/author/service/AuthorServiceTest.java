package com.example.boot.author.service;

import com.example.boot.author.dto.AuthorDTO;
import com.example.boot.author.entity.Author;
import com.example.boot.author.mapper.AuthorMapper;
import com.example.boot.author.repository.AuthorRepository;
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
class AuthorServiceTest {

    @Mock
    private AuthorRepository authorRepository;

    private final AuthorMapper authorMapper = Mappers.getMapper(AuthorMapper.class);

    private AuthorService authorService;

    @BeforeEach
    void setUp() {
        authorService = new AuthorService(authorRepository, authorMapper);
    }

    @Test
    void listMapsRepositoryEntitiesToDtos() {
        var author = new Author();
        author.setId(7L);
        author.setName("Ada Lovelace");
        when(authorRepository.findAll()).thenReturn(List.of(author));

        var result = authorService.list();

        assertEquals(1, result.size());
        assertEquals(7L, result.getFirst().getId());
        assertEquals("Ada Lovelace", result.getFirst().getName());
    }

    @Test
    void createMapsAndSavesAuthor() {
        var dto = new AuthorDTO();
        dto.setId(7L);
        dto.setName("Ada Lovelace");

        authorService.create(dto);

        var captor = org.mockito.ArgumentCaptor.forClass(Author.class);
        verify(authorRepository).save(captor.capture());
        assertNull(captor.getValue().getId());
        assertEquals("Ada Lovelace", captor.getValue().getName());
    }

    @Test
    void deleteRemovesFoundAuthor() {
        var author = new Author();
        when(authorRepository.findById(7L)).thenReturn(Optional.of(author));

        authorService.deleteByAuthorId(7L);

        verify(authorRepository).delete(author);
    }

    @Test
    void deleteMissingAuthorThrowsNotFound() {
        when(authorRepository.findById(7L)).thenReturn(Optional.empty());

        var exception = assertThrows(ApiException.class, () -> authorService.deleteByAuthorId(7L));

        assertEquals("Resource not found", exception.getMessage());
        verify(authorRepository, never()).delete(any());
    }
}

