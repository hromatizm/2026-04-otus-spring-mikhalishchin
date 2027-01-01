package ru.otus.hw.converters;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import ru.otus.hw.dto.BookDto;
import ru.otus.hw.dto.BookWithCommentsDto;
import ru.otus.hw.dto.CommentDto;
import ru.otus.hw.models.BookDetails;

import java.util.List;

import static java.util.Collections.emptyList;

@RequiredArgsConstructor
@Component
public class BookConverter {

    private final AuthorConverter authorConverter;

    private final GenreConverter genreConverter;

    public BookDto toDto(BookDetails book) {
        if (book == null) {
            return null;
        }
        var genreDtos = genreConverter.toDtoList(book.getGenres());
        var authorDto = authorConverter.toDto(book.getAuthor());

        return new BookDto(book.getId(), book.getTitle(), authorDto, genreDtos);
    }

    public List<BookDto> toDtoList(List<BookDetails> books) {
        if (books == null) {
            return emptyList();
        }
        return books.stream()
                .map(this::toDto)
                .toList();
    }

    public BookWithCommentsDto toDto(BookDetails book, List<CommentDto> commentDtos) {
        if (book == null) {
            return null;
        }
        var genreDtos = genreConverter.toDtoList(book.getGenres());
        var authorDto = authorConverter.toDto(book.getAuthor());

        return new BookWithCommentsDto(book.getId(), book.getTitle(), authorDto, genreDtos, commentDtos);
    }
}
