package com.example.boot.author.service;

import com.example.boot.author.dto.AuthorDTO;
import com.example.boot.author.mapper.AuthorMapper;
import com.example.boot.author.repository.AuthorRepository;
import com.example.boot.exeption.ApiException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AuthorService {

    private final AuthorRepository authorRepository;

    private final AuthorMapper authorMapper;

    public List<AuthorDTO> list() {
        return authorRepository.findAll()
                .stream()
                .map(authorMapper::toDto)
                .toList();
    }

    @Transactional
    public void create(AuthorDTO authorDTO) {
        final var author = authorMapper.toEntity(authorDTO);
        authorRepository.save(author);
    }

    @Transactional
    public void deleteByAuthorId(Long authorId) {
        var author = authorRepository.findById(authorId)
                .orElseThrow(ApiException::notFound);
        authorRepository.delete(author);
    }

}
