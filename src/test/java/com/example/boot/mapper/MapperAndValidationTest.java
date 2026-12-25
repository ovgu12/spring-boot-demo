package com.example.boot.mapper;

import com.example.boot.author.dto.AuthorDTO;
import com.example.boot.author.entity.Author;
import com.example.boot.author.mapper.AuthorMapper;
import com.example.boot.book.dto.BookDTO;
import com.example.boot.book.mapper.BookMapper;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import jakarta.validation.Validation;

import static org.junit.jupiter.api.Assertions.*;

class MapperAndValidationTest {

    private final AuthorMapper authorMapper = Mappers.getMapper(AuthorMapper.class);
    private final BookMapper bookMapper = Mappers.getMapper(BookMapper.class);

    @Test
    void authorMapperTransfersNameAndEntityIdToDto() {
        assertNull(authorMapper.toEntity(null));
        assertNull(authorMapper.toDto(null));
        var dto = new AuthorDTO();
        dto.setId(99L);
        dto.setName("Ada");

        var entity = authorMapper.toEntity(dto);
        assertNull(entity.getId());
        assertEquals("Ada", entity.getName());

        entity.setId(12L);
        var mappedDto = authorMapper.toDto(entity);
        assertEquals(12L, mappedDto.getId());
        assertEquals("Ada", mappedDto.getName());
    }

    @Test
    void bookMapperTransfersTitleAndEntityIdToDto() {
        assertNull(bookMapper.toEntity(null));
        assertNull(bookMapper.toDTO(null));
        var dto = new BookDTO();
        dto.setId(99L);
        dto.setTitle("Clean Code");

        var entity = bookMapper.toEntity(dto);
        assertNull(entity.getId());
        assertNull(entity.getAuthor());
        assertEquals("Clean Code", entity.getTitle());

        entity.setId(12L);
        var mappedDto = bookMapper.toDTO(entity);
        assertEquals(12L, mappedDto.getId());
        assertEquals("Clean Code", mappedDto.getTitle());
    }

    @Test
    void dtoConstraintsAndCustomAuthorConstraintAreApplied() {
        try (var factory = Validation.buildDefaultValidatorFactory()) {
            var validator = factory.getValidator();
            var authorDto = new AuthorDTO();
            authorDto.setName(" ");
            assertFalse(validator.validate(authorDto).isEmpty());
            authorDto.setName("Ada");
            assertTrue(validator.validate(authorDto).isEmpty());

            var bookDto = new BookDTO();
            bookDto.setTitle("x");
            assertFalse(validator.validate(bookDto).isEmpty());
            bookDto.setTitle("Clean Code");
            assertTrue(validator.validate(bookDto).isEmpty());

            var author = new Author();
            author.setName("xxx");
            assertFalse(validator.validate(author).isEmpty());
            author.setName("Ada");
            assertTrue(validator.validate(author).isEmpty());
        }
    }
}

