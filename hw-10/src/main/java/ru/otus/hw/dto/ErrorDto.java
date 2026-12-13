package ru.otus.hw.dto;

public record ErrorDto(
        int status,
        String message
) {
}