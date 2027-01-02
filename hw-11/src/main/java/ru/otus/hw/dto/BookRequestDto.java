package ru.otus.hw.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.util.List;

public record BookRequestDto(
        @NotBlank(message = "Title must not be blank")
        String title,

        @NotNull(message = "Author id must not be null")
        @Positive(message = "Author id must be positive")
        Long authorId,

        @NotEmpty(message = "Genres must not be empty")
        List<@NotNull(message = "Genre id must not be null")
        @Positive(message = "Genre id must be positive") Long> genreIds) {
}