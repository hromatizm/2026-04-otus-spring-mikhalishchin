package ru.otus.hw.converters;

import org.springframework.stereotype.Component;
import ru.otus.hw.dto.AuthorDto;
import ru.otus.hw.models.Author;

import java.util.List;

import static java.util.Collections.emptyList;

@Component
public class AuthorConverter {

    public AuthorDto toDto(Author author) {
        if (author == null) {
            return null;
        }
        return new AuthorDto(author.getId(), author.getFullName());
    }

    public List<AuthorDto> toDtoList(List<Author> authors) {
        if (authors == null) {
            return emptyList();
        }
        return authors.stream()
                .map(this::toDto)
                .toList();
    }

    public Author toModel(AuthorDto dto) {
        if (dto == null) {
            return null;
        }
        return new Author(dto.id(), dto.fullName());
    }

    public List<Author> toModelList(List<AuthorDto> dtos) {
        if (dtos == null) {
            return emptyList();
        }
        return dtos.stream()
                .map(this::toModel)
                .toList();
    }
}
