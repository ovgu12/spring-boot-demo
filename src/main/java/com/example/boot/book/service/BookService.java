package com.example.boot.book.service;

import com.example.boot.author.repository.AuthorRepository;
import com.example.boot.book.dto.BookDTO;
import com.example.boot.book.mapper.BookMapper;
import com.example.boot.book.repository.BookRepository;
import com.example.boot.exeption.ApiException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class BookService {

    private final BookRepository bookRepository;

    private final AuthorRepository authorRepository;

    private final BookMapper bookMapper;

    public List<BookDTO> list() {
        return bookRepository.findAll().stream().map(bookMapper::toDTO).toList();
    }

    @Transactional(propagation = Propagation.REQUIRED)
    public void createByAuthorId(Long authorId, BookDTO bookDTO) {
        var book = bookMapper.toEntity(bookDTO);
        var author = authorRepository.findById(authorId)
                .orElseThrow(ApiException::notFound);
        author.getBooks().add(book);
        book.setAuthor(author);
        bookRepository.save(book);
    }

    public BookDTO getById(Long bookId) {
        var book = bookRepository.findById(bookId)
                .orElseThrow(ApiException::notFound);
        return bookMapper.toDTO(book);
    }

    @Transactional
    public void deleteById(Long bookId) {
        var book = bookRepository.findById(bookId)
                .orElseThrow(ApiException::notFound);
        bookRepository.delete(book);
    }

}
