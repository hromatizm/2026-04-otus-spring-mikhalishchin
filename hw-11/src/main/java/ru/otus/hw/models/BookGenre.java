package ru.otus.hw.models;

import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

@Table("books_genres")
public record BookGenre(
        @Column("book_id") Long bookId,
        @Column("genre_id") Long genreId) {
}
