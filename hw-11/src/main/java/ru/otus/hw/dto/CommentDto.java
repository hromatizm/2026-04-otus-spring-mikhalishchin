package ru.otus.hw.dto;

public record CommentDto(
        Long id,
        String text,
        Long bookId
) {
}
