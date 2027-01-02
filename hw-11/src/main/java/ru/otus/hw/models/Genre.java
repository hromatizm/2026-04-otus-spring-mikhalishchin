package ru.otus.hw.models;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

@Table(name = "genres")
public record Genre(
        @Id Long id,
        @Column("name") String name) {

    public Genre(String name) {
        this(null, name);
    }
}
