package ru.otus.hw.models;

public record CommentDetails(
        Long id,
        String text,
        BookDetails book) {
}