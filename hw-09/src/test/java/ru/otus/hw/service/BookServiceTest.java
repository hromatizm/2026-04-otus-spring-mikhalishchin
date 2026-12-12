package ru.otus.hw.service;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import ru.otus.hw.exceptions.EntityNotFoundException;
import ru.otus.hw.models.Author;
import ru.otus.hw.models.Book;
import ru.otus.hw.models.Genre;
import ru.otus.hw.repositories.BookRepository;
import ru.otus.hw.repositories.CommentRepository;
import ru.otus.hw.services.BookService;
import ru.otus.hw.services.BookServiceImpl;

import java.util.List;
import java.util.Set;
import java.util.stream.IntStream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("Сервис для работы с книгами")
@Import(BookServiceImpl.class)
public class BookServiceTest extends AbstractServiceTest {

    private final static Long NON_EXISTING_ID = 100L;

    @Autowired
    private CommentRepository commentRepository;

    @Autowired
    private BookRepository bookRepository;

    @Autowired
    private BookService bookService;

    @Test
    @DirtiesContext(methodMode = DirtiesContext.MethodMode.AFTER_METHOD)
    @DisplayName("должен создать новую книгу")
    void shouldCreateBook() {
        var authorId = 1L;
        var genreId = 1L;
        var title = "New book title";

        var createdBook = bookService.insert(title, authorId, Set.of(genreId));

        assertThat(createdBook.getId()).isNotNull();

        var actualBook = bookRepository.findById(createdBook.getId()).orElseThrow();
        assertThat(actualBook.getTitle()).isEqualTo(title);
        assertThat(actualBook.getAuthor().getId()).isEqualTo(authorId);
        assertThat(actualBook.getGenres())
                .extracting(Genre::getId)
                .containsExactly(genreId);
    }

    @ParameterizedTest
    @MethodSource("getDbBooks")
    @DisplayName("должен найти книгу по id")
    void shouldFindBookById(Book expectedBook) {
        var actualBook = bookService.findById(expectedBook.getId())
                .orElseThrow();

        assertThat(actualBook)
                .isEqualTo(expectedBook)
                .usingRecursiveComparison();
    }

    @Test
    @DisplayName("должен найти список всех книг с авторами и жанрами")
    void shouldFindBooksList() {
        var dbBooks = getDbBooks();
        var actualBooks = bookService.findAll();

        assertThat(actualBooks)
                .containsExactlyInAnyOrderElementsOf(dbBooks)
                .usingRecursiveComparison();
    }

    @Test
    @DirtiesContext(methodMode = DirtiesContext.MethodMode.AFTER_METHOD)
    @DisplayName("должен обновить существующую книгу")
    void shouldUpdateBook() {
        var newTitle = "New title";
        var authorId = 3L;
        var genreId = 3L;

        var existingBook = bookRepository.findById(1L).orElseThrow();

        assertThat(existingBook)
                .satisfies(b -> {
                    assertThat(b.getTitle()).isNotEqualTo(newTitle);
                    assertThat(b.getAuthor().getId()).isNotEqualTo(authorId);
                    assertThat(b.getGenres()).extracting(Genre::getId).doesNotContain(genreId);
                });

        var updatedBook = bookService.update(existingBook.getId(), newTitle, authorId, Set.of(genreId));

        assertThat(updatedBook)
                .satisfies(b -> {
                    assertThat(b.getId()).isEqualTo(existingBook.getId());
                    assertThat(b.getTitle()).isEqualTo(newTitle);
                    assertThat(b.getAuthor().getId()).isEqualTo(authorId);
                    assertThat(b.getGenres()).extracting(Genre::getId).containsExactly(genreId);
                });
    }

    @Test
    @DisplayName("должен кинуть исключение при обновлении несуществующей книги")
    void shouldThrowWhileUpdateIfNotFound() {
        var authorId = 1L;
        var genreId = 1L;

        assertThatThrownBy(() -> bookService.update(NON_EXISTING_ID, "BookTitle_10500", authorId, Set.of(genreId)))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessage("Book with id %d not found".formatted(NON_EXISTING_ID));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @DisplayName("должен кинуть исключение при создании книги без жанров")
    void shouldThrowWhileInsertIfGenresEmpty(Set<Long> genresIds) {
        var authorId = 1L;

        assertThatThrownBy(() -> bookService.insert("Title", authorId, genresIds))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Genres ids must not be null");
    }

    @ParameterizedTest
    @NullAndEmptySource
    @DisplayName("должен кинуть исключение при обновлении книги без жанров")
    void shouldThrowWhileUpdateIfGenresEmpty(Set<Long> genresIds) {
        var bookId = 1L;
        var authorId = 1L;

        assertThat(bookRepository.findById(bookId)).isNotEmpty();

        assertThatThrownBy(() -> bookService.update(bookId, "Title", authorId, genresIds))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Genres ids must not be null");
    }

    @Test
    @DisplayName("должен кинуть исключение при создании книги с несуществующим автором")
    void shouldThrowWhileInsertIfAuthorNotFound() {
        assertThatThrownBy(() -> bookService.insert("Title", NON_EXISTING_ID, Set.of(1L)))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessage("Author with id %d not found".formatted(NON_EXISTING_ID));
    }

    @Test
    @DisplayName("должен кинуть исключение при обновлении книги с несуществующим автором")
    void shouldThrowWhileUpdateIfAuthorNotFound() {
        var bookId = 1L;

        assertThat(bookRepository.findById(bookId)).isNotEmpty();

        assertThatThrownBy(() -> bookService.update(bookId, "Title", NON_EXISTING_ID, Set.of(1L)))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessage("Author with id %d not found".formatted(NON_EXISTING_ID));
    }

    @Test
    @DisplayName("должен кинуть исключение при создании книги с несуществующим жанром")
    void shouldThrowWhileInsertIfGenreNotFound() {
        var authorId = 1L;

        assertThatThrownBy(() -> bookService.insert("Title", authorId, Set.of(NON_EXISTING_ID)))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessage("One or all genres with ids %s not found".formatted(Set.of(NON_EXISTING_ID)));
    }

    @Test
    @DisplayName("должен кинуть исключение, если при создании книги найдена только часть жанров")
    void shouldThrowWhileInsertIfSomeGenresNotFound() {
        var authorId = 1L;

        assertThatThrownBy(() -> bookService.insert("Title", authorId, Set.of(1L, NON_EXISTING_ID)))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessageContaining("One or all genres with ids")
                .hasMessageContaining(NON_EXISTING_ID.toString());
    }

    @Test
    @DisplayName("должен кинуть исключение при обновлении книги с несуществующим жанром")
    void shouldThrowWhileUpdateIfGenreNotFound() {
        var bookId = 1L;
        var authorId = 1L;

        assertThat(bookRepository.findById(bookId)).isNotEmpty();

        assertThatThrownBy(() -> bookService.update(bookId, "Title", authorId, Set.of(NON_EXISTING_ID)))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessage("One or all genres with ids %s not found".formatted(Set.of(NON_EXISTING_ID)));
    }

    @Test
    @DirtiesContext(methodMode = DirtiesContext.MethodMode.AFTER_METHOD)
    @DisplayName("должен удалить существующую книгу")
    void shouldDeleteBook() {
        var bookId = 1L;

        assertThat(bookRepository.findById(bookId)).isNotEmpty();

        bookService.deleteById(bookId);

        assertThat(bookRepository.findById(bookId)).isEmpty();
    }

    @Test
    @DirtiesContext(methodMode = DirtiesContext.MethodMode.AFTER_METHOD)
    @DisplayName("должен удалить комментарии вместе с книгой")
    void shouldDeleteCommentsWithBook() {
        var bookId = 1L;

        assertThat(commentRepository.findAllByBookId(bookId)).isNotEmpty();

        bookService.deleteById(bookId);

        assertThat(bookRepository.findById(bookId)).isEmpty();
        assertThat(commentRepository.findAllByBookId(bookId)).isEmpty();
    }
}
