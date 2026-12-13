package ru.otus.hw.dto;

import java.util.List;

public record BookRequestDto(
        String title,
        long authorId,
        List<Long> genreIds
) {
}