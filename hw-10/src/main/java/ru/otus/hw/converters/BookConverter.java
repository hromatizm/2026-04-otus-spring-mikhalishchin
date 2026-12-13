package ru.otus.hw.converters;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import ru.otus.hw.dto.BookDto;
import ru.otus.hw.models.Book;
import ru.otus.hw.models.Genre;

@RequiredArgsConstructor
@Component
public class BookConverter {

    private final AuthorConverter authorConverter;

    private final GenreConverter genreConverter;

    public BookDto toDto(Book book) {
        if (book == null) {
            return null;
        }

        var genreDtos = book.getGenres()
                .stream()
                .map(genreConverter::toDto)
                .toList();
        var authorDto = authorConverter.toDto(book.getAuthor());

        return new BookDto(
                book.getId(),
                book.getTitle(),
                authorDto,
                genreDtos
        );
    }

    public Book toModel(BookDto dto) {
        if (dto == null) {
            return null;
        }

        var genres = dto.genres()
                .stream()
                .map(genreConverter::toModel)
                .toList();
        var author = authorConverter.toModel(dto.author());

        return new Book(
                dto.id(),
                dto.title(),
                author,
                genres
        );

    }
}
