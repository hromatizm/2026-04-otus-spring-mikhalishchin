package ru.otus.hw.converters;

import org.springframework.stereotype.Component;
import ru.otus.hw.dto.AuthorDto;
import ru.otus.hw.models.Author;

@Component
public class AuthorConverter {

    public AuthorDto toDto(Author author) {
        if (author == null) {
            return null;
        }
        return new AuthorDto(author.getId(), author.getFullName());
    }

    public Author toModel(AuthorDto dto) {
        if (dto == null) {
            return null;
        }
        return new Author(dto.id(), dto.fullName());
    }
}
