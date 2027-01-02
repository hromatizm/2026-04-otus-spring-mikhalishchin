package ru.otus.hw.repositories;

import lombok.RequiredArgsConstructor;
import org.springframework.r2dbc.core.DatabaseClient;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import ru.otus.hw.models.Author;
import ru.otus.hw.models.BookDetails;
import ru.otus.hw.models.Genre;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RequiredArgsConstructor
public class BookRepositoryCustomImpl implements BookRepositoryCustom {

    private static final String SELECT_FROM_BOOKS = """
            SELECT b.id AS book_id, b.title AS title,
                   a.id AS author_id, a.full_name AS author_name,
                   g.id AS genre_id, g.name AS genre_name
            FROM books b
            LEFT JOIN authors a ON a.id = b.author_id
            LEFT JOIN books_genres bg ON bg.book_id = b.id
            LEFT JOIN genres g ON g.id = bg.genre_id
            """;

    private final DatabaseClient client;

    @Override
    public Flux<BookDetails> findAllWithAuthorAndGenres() {
        return client.sql(SELECT_FROM_BOOKS + " ORDER BY b.id")
                .map((row, meta) -> toRow(row))
                .all()
                .bufferUntilChanged(BookRow::bookId)
                .flatMapIterable(BookRepositoryCustomImpl::mapRowsToBookDetails);
    }

    @Override
    public Mono<BookDetails> findByIdWithAuthorAndGenres(Long id) {
        return client.sql(SELECT_FROM_BOOKS + " WHERE b.id = :id")
                .bind("id", id)
                .map((row, meta) -> toRow(row))
                .all()
                .collectList()
                .flatMap(rows -> Mono.justOrEmpty(mapRowsToBookDetails(rows).stream().findFirst()));
    }

    private static BookRow toRow(io.r2dbc.spi.Readable row) {
        return new BookRow(
                row.get("book_id", Long.class),
                row.get("title", String.class),
                row.get("author_id", Long.class),
                row.get("author_name", String.class),
                row.get("genre_id", Long.class),
                row.get("genre_name", String.class));
    }

    private static List<BookDetails> mapRowsToBookDetails(List<BookRow> rows) {
        Map<Long, BookDetails> result = new LinkedHashMap<>();
        for (BookRow row : rows) {
            BookDetails details = result.computeIfAbsent(row.bookId(), id -> new BookDetails(
                    row.bookId(),
                    row.title(),
                    mapAuthor(row),
                    new ArrayList<>()));
            addGenre(details, row);
        }
        return new ArrayList<>(result.values());
    }

    private static Author mapAuthor(BookRow row) {
        return row.authorId() == null ? null : new Author(row.authorId(), row.authorName());
    }

    private static void addGenre(BookDetails details, BookRow row) {
        if (row.genreId() != null) {
            details.genres().add(new Genre(row.genreId(), row.genreName()));
        }
    }

    private record BookRow(Long bookId, String title,
                           Long authorId, String authorName,
                           Long genreId, String genreName) {
    }
}
