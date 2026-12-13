package ru.otus.hw.converters;

import org.springframework.stereotype.Component;
import ru.otus.hw.dto.GenreDto;
import ru.otus.hw.models.Genre;

import java.util.List;

import static java.util.Collections.emptyList;

@Component
public class GenreConverter {

    public GenreDto toDto(Genre genre) {
        if (genre == null) {
            return null;
        }
        return new GenreDto(genre.getId(), genre.getName());
    }

    public List<GenreDto> toDtoList(List<Genre> genres) {
        if (genres == null) {
            return emptyList();
        }
        return genres.stream()
                .map(this::toDto)
                .toList();
    }

    public Genre toModel(GenreDto dto) {
        if (dto == null) {
            return null;
        }
        return new Genre(dto.id(), dto.name());
    }

    public List<Genre> toModelList(List<GenreDto> dtos) {
        if (dtos == null) {
            return emptyList();
        }
        return dtos.stream()
                .map(this::toModel)
                .toList();
    }
}
