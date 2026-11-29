package com.example.boot.author.controller;

import com.example.boot.author.dto.AuthorDTO;
import com.example.boot.author.service.AuthorService;
import com.example.boot.book.dto.BookDTO;
import com.example.boot.book.service.BookService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/authors")
@RequiredArgsConstructor
public class AuthorController {

    private final AuthorService authorService;

    private final BookService bookService;

    @GetMapping
    public List<AuthorDTO> list() {
        return authorService.list();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public void create(@Valid @RequestBody AuthorDTO authorDTO) {
        authorService.create(authorDTO);
    }

    @DeleteMapping(value = "/{authorId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteByAuthor(@PathVariable("authorId") Long authorId) {
        authorService.deleteByAuthorId(authorId);
    }

    @PostMapping(value = "/{authorId}/books")
    @ResponseStatus(HttpStatus.CREATED)
    public void createBook(@PathVariable("authorId") Long authorId, @Valid @RequestBody BookDTO bookDTO) {
        bookService.createByAuthorId(authorId, bookDTO);
    }

}
