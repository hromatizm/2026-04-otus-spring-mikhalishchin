package ru.otus.hw.models;

import java.util.List;

public record BookDetails(
        Long id,
        String title,
        Author author,
        List<Genre> genres) {
}

