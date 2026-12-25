package com.example.boot.scheduling;

import com.example.boot.author.entity.Author;
import com.example.boot.book.entity.Book;
import com.example.boot.book.repository.BookRepository;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.mockito.Mockito.*;

class SchedulerConfigTest {

    @Test
    void scheduledMethodQueriesBooksAndReadsAuthorNames() {
        var repository = mock(BookRepository.class);
        var author = new Author();
        author.setName("Ada");
        var book = new Book();
        book.setAuthor(author);
        when(repository.queryAll()).thenReturn(List.of(book));

        new SchedulerConfig(repository).debugRepository();

        verify(repository).queryAll();
    }

    @Test
    void scheduledMethodHandlesNoBooks() {
        var repository = mock(BookRepository.class);
        when(repository.queryAll()).thenReturn(List.of());

        new SchedulerConfig(repository).debugRepository();

        verify(repository).queryAll();
    }
}

