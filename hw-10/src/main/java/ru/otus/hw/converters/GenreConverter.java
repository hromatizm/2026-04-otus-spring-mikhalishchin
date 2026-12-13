package ru.otus.hw.converters;

import org.springframework.stereotype.Component;
import ru.otus.hw.dto.GenreDto;
import ru.otus.hw.models.Genre;

@Component
public class GenreConverter {

    public GenreDto toDto(Genre genre) {
        if (genre == null) {
            return null;
        }

        return new GenreDto(genre.getId(), genre.getName());
    }

    public Genre toModel(GenreDto dto) {
        if (dto == null) {
            return null;
        }

        return new Genre(dto.id(), dto.name());
    }
}
