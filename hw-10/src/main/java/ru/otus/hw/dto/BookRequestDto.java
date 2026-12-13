package ru.otus.hw.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record BookRequestDto(
        @NotBlank(message = "Title must not be blank")
        String title,

        @NotNull(message = "Author id must not be null")
        Long authorId,

        @NotEmpty(message = "Genres must not be empty")
        List<Long> genreIds
) {
}