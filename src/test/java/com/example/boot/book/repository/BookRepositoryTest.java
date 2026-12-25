package com.example.boot.book.repository;

import com.example.boot.author.entity.Author;
import com.example.boot.author.repository.AuthorRepository;
import com.example.boot.book.entity.Book;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.assertEquals;

@DataJpaTest
@ActiveProfiles("test")
class BookRepositoryTest {

    @Autowired
    private BookRepository bookRepository;

    @Autowired
    private AuthorRepository authorRepository;

    @Test
    void queryAllLoadsBooksAndTheirAuthors() {
        var author = new Author();
        author.setName("Ada");
        authorRepository.save(author);
        var book = new Book();
        book.setTitle("Analytical Engine");
        book.setAuthor(author);
        bookRepository.save(book);

        var result = bookRepository.queryAll();

        assertEquals(1, result.size());
        assertEquals("Analytical Engine", result.getFirst().getTitle());
        assertEquals("Ada", result.getFirst().getAuthor().getName());
    }
}

