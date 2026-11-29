package com.example.boot.book.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class BookDTO {
    private Long id;

    @NotBlank
    @Size(min = 3, max = 50)
    private String title;
}
