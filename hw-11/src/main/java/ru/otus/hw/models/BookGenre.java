package ru.otus.hw.models;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

@Table("books_genres")
public record BookGenre(
        @Id Long id,
        @Column("book_id") Long bookId,
        @Column("genre_id") Long genreId) {

    public BookGenre(Long bookId, Long genreId) {
        this(null, bookId, genreId);
    }
}
