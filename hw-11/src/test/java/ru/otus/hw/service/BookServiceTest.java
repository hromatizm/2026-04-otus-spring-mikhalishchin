package ru.otus.hw.service;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Import;
import org.springframework.test.annotation.DirtiesContext;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;
import ru.otus.hw.exceptions.EntityNotFoundException;
import ru.otus.hw.models.BookDetails;
import ru.otus.hw.models.Genre;
import ru.otus.hw.repositories.BookRepository;
import ru.otus.hw.repositories.CommentRepository;
import ru.otus.hw.services.BookService;
import ru.otus.hw.services.BookServiceImpl;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("Сервис для работы с книгами")
@Import(BookServiceImpl.class)
public class BookServiceTest extends AbstractServiceTest {

    private static final long NON_EXISTING_ID = 100L;

    @Autowired
    private CommentRepository commentRepository;

    @Autowired
    private BookRepository bookRepository;

    @Autowired
    private BookService bookService;

    private void assertError(Mono<?> mono, Class<? extends Throwable> type, String message) {
        StepVerifier.create(mono)
                .expectErrorSatisfies(e -> assertThat(e).isInstanceOf(type).hasMessage(message))
                .verify();
    }

    @Test
    @DirtiesContext(methodMode = DirtiesContext.MethodMode.AFTER_METHOD)
    @DisplayName("должен создать новую книгу")
    void shouldCreateBook() {
        var authorId = 1L;
        var genreId = 1L;
        var title = "New book title";

        var created = bookService.insert(title, authorId, Set.of(genreId)).block();

        assertThat(created).isNotNull();
        assertThat(created.id()).isNotNull();

        StepVerifier.create(bookRepository.findByIdWithAuthorAndGenres(created.id()))
                .assertNext(actual -> {
                    assertThat(actual.title()).isEqualTo(title);
                    assertThat(actual.author().id()).isEqualTo(authorId);
                    assertThat(actual.genres()).extracting(Genre::id).containsExactly(genreId);
                })
                .verifyComplete();
    }

    @ParameterizedTest
    @MethodSource("getDbBooks")
    @DisplayName("должен найти книгу по id")
    void shouldFindBookById(BookDetails expectedBook) {
        StepVerifier.create(bookService.findById(expectedBook.id()))
                .assertNext(actual -> assertThat(actual)
                        .usingRecursiveComparison()
                        .ignoringCollectionOrder()
                        .isEqualTo(expectedBook))
                .verifyComplete();
    }

    @Test
    @DisplayName("должен найти список всех книг с авторами и жанрами")
    void shouldFindBooksList() {
        var dbBooks = getDbBooks();

        StepVerifier.create(bookService.findAll().collectList())
                .assertNext(actual -> assertThat(actual)
                        .usingRecursiveFieldByFieldElementComparatorIgnoringFields()
                        .containsExactlyInAnyOrderElementsOf(dbBooks))
                .verifyComplete();
    }

    @Test
    @DirtiesContext(methodMode = DirtiesContext.MethodMode.AFTER_METHOD)
    @DisplayName("должен обновить существующую книгу")
    void shouldUpdateBook() {
        var newTitle = "New title";
        var authorId = 3L;
        var genreId = 3L;

        var existing = bookRepository.findByIdWithAuthorAndGenres(1L).block();

        assertThat(existing).isNotNull();
        assertThat(existing.title()).isNotEqualTo(newTitle);
        assertThat(existing.author().id()).isNotEqualTo(authorId);
        assertThat(existing.genres()).extracting(Genre::id).doesNotContain(genreId);

        StepVerifier.create(bookService.update(existing.id(), newTitle, authorId, Set.of(genreId)))
                .assertNext(updated -> {
                    assertThat(updated.id()).isEqualTo(existing.id());
                    assertThat(updated.title()).isEqualTo(newTitle);
                    assertThat(updated.author().id()).isEqualTo(authorId);
                    assertThat(updated.genres()).extracting(Genre::id).containsExactly(genreId);
                })
                .verifyComplete();
    }

    @Test
    @DisplayName("должен кинуть исключение при обновлении несуществующей книги")
    void shouldThrowWhileUpdateIfNotFound() {
        assertError(bookService.update(NON_EXISTING_ID, "BookTitle_10500", 1L, Set.of(1L)),
                EntityNotFoundException.class,
                "Book with id %d not found".formatted(NON_EXISTING_ID));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @DisplayName("должен кинуть исключение при создании книги без жанров")
    void shouldThrowWhileInsertIfGenresEmpty(Set<Long> genresIds) {
        assertError(bookService.insert("Title", 1L, genresIds),
                IllegalArgumentException.class, "Genres ids must not be null");
    }

    @ParameterizedTest
    @NullAndEmptySource
    @DisplayName("должен кинуть исключение при обновлении книги без жанров")
    void shouldThrowWhileUpdateIfGenresEmpty(Set<Long> genresIds) {
        assertError(bookService.update(1L, "Title", 1L, genresIds),
                IllegalArgumentException.class, "Genres ids must not be null");
    }

    @Test
    @DisplayName("должен кинуть исключение при создании книги с несуществующим автором")
    void shouldThrowWhileInsertIfAuthorNotFound() {
        assertError(bookService.insert("Title", NON_EXISTING_ID, Set.of(1L)),
                EntityNotFoundException.class,
                "Author with id %d not found".formatted(NON_EXISTING_ID));
    }

    @Test
    @DisplayName("должен кинуть исключение при обновлении книги с несуществующим автором")
    void shouldThrowWhileUpdateIfAuthorNotFound() {
        assertError(bookService.update(1L, "Title", NON_EXISTING_ID, Set.of(1L)),
                EntityNotFoundException.class,
                "Author with id %d not found".formatted(NON_EXISTING_ID));
    }

    @Test
    @DisplayName("должен кинуть исключение при создании книги с несуществующим жанром")
    void shouldThrowWhileInsertIfGenreNotFound() {
        assertError(bookService.insert("Title", 1L, Set.of(NON_EXISTING_ID)),
                EntityNotFoundException.class,
                "One or all genres with ids %s not found".formatted(Set.of(NON_EXISTING_ID)));
    }

    @Test
    @DisplayName("должен кинуть исключение, если при создании книги найдена только часть жанров")
    void shouldThrowWhileInsertIfSomeGenresNotFound() {
        StepVerifier.create(bookService.insert("Title", 1L, Set.of(1L, NON_EXISTING_ID)))
                .expectErrorSatisfies(e -> assertThat(e)
                        .isInstanceOf(EntityNotFoundException.class)
                        .hasMessageContaining("One or all genres with ids")
                        .hasMessageContaining(String.valueOf(NON_EXISTING_ID)))
                .verify();
    }

    @Test
    @DisplayName("должен кинуть исключение при обновлении книги с несуществующим жанром")
    void shouldThrowWhileUpdateIfGenreNotFound() {
        assertError(bookService.update(1L, "Title", 1L, Set.of(NON_EXISTING_ID)),
                EntityNotFoundException.class,
                "One or all genres with ids %s not found".formatted(Set.of(NON_EXISTING_ID)));
    }

    @Test
    @DirtiesContext(methodMode = DirtiesContext.MethodMode.AFTER_METHOD)
    @DisplayName("должен удалить существующую книгу")
    void shouldDeleteBook() {
        var bookId = 1L;

        StepVerifier.create(bookRepository.findById(bookId)).expectNextCount(1).verifyComplete();

        StepVerifier.create(bookService.deleteById(bookId)).verifyComplete();

        StepVerifier.create(bookRepository.findById(bookId)).verifyComplete();
    }

    @Test
    @DirtiesContext(methodMode = DirtiesContext.MethodMode.AFTER_METHOD)
    @DisplayName("должен удалить комментарии вместе с книгой")
    void shouldDeleteCommentsWithBook() {
        var bookId = 1L;

        StepVerifier.create(commentRepository.findAllByBookId(bookId).count())
                .assertNext(count -> assertThat(count).isPositive())
                .verifyComplete();

        StepVerifier.create(bookService.deleteById(bookId)).verifyComplete();

        StepVerifier.create(bookRepository.findById(bookId)).verifyComplete();
        StepVerifier.create(commentRepository.findAllByBookId(bookId)).verifyComplete();
    }
}