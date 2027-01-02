package ru.otus.hw.models;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

@Table("comments")
public record Comment(
        @Id Long id,
        String text,
        @Column("book_id") Long bookId) {

    public Comment(String text, Long bookId) {
        this(null, text, bookId);
    }
}