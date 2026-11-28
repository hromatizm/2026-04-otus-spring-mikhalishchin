package ru.otus.hw.service;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Import;
import ru.otus.hw.exceptions.EntityNotFoundException;
import ru.otus.hw.models.Book;
import ru.otus.hw.models.Genre;
import ru.otus.hw.repositories.BookRepository;
import ru.otus.hw.repositories.CommentRepository;
import ru.otus.hw.services.BookService;
import ru.otus.hw.services.BookServiceImpl;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("Сервис для работы с книгами")
@Import(BookServiceImpl.class)
public class BookServiceTest extends AbstractServiceTest {

    private final static String NON_EXISTING_ID = "100";

    @Autowired
    private CommentRepository commentRepository;

    @Autowired
    private BookRepository bookRepository;

    @Autowired
    private BookService bookService;

    @Test
    @DisplayName("должен создать новую книгу")
    void shouldCreateBook() {
        var authorId = "1";
        var genreId = "1";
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
    @DisplayName("должен обновить существующую книгу")
    void shouldUpdateBook() {
        var newTitle = "New title";
        var authorId = "3";
        var genreId = "3";

        var existingBook = bookRepository.findById("1").orElseThrow();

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
        var authorId = "1";
        var genreId = "1";

        assertThatThrownBy(() -> bookService.update(NON_EXISTING_ID, "BookTitle_10500", authorId, Set.of(genreId)))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessage("Book with id %s not found".formatted(NON_EXISTING_ID));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @DisplayName("должен кинуть исключение при создании книги без жанров")
    void shouldThrowWhileInsertIfGenresEmpty(Set<String> genresIds) {
        assertThatThrownBy(() -> bookService.insert("Title", "1", genresIds))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Genres ids must not be null");
    }

    @ParameterizedTest
    @NullAndEmptySource
    @DisplayName("должен кинуть исключение при обновлении книги без жанров")
    void shouldThrowWhileUpdateIfGenresEmpty(Set<String> genresIds) {
        var bookId = "1";

        assertThat(bookRepository.findById(bookId)).isNotEmpty();

        assertThatThrownBy(() -> bookService.update(bookId, "Title", "1", genresIds))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Genres ids must not be null");
    }

    @Test
    @DisplayName("должен кинуть исключение при создании книги с несуществующим автором")
    void shouldThrowWhileInsertIfAuthorNotFound() {
        assertThatThrownBy(() -> bookService.insert("Title", NON_EXISTING_ID, Set.of("1")))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessage("Author with id %s not found".formatted(NON_EXISTING_ID));
    }

    @Test
    @DisplayName("должен кинуть исключение при обновлении книги с несуществующим автором")
    void shouldThrowWhileUpdateIfAuthorNotFound() {
        var bookId = "1";

        assertThat(bookRepository.findById(bookId)).isNotEmpty();

        assertThatThrownBy(() -> bookService.update(bookId, "Title", NON_EXISTING_ID, Set.of("1")))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessage("Author with id %s not found".formatted(NON_EXISTING_ID));
    }

    @Test
    @DisplayName("должен кинуть исключение при создании книги с несуществующим жанром")
    void shouldThrowWhileInsertIfGenreNotFound() {
        assertThatThrownBy(() -> bookService.insert("Title", "1", Set.of(NON_EXISTING_ID)))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessage("One or all genres with ids %s not found".formatted(Set.of(NON_EXISTING_ID)));
    }

    @Test
    @DisplayName("должен кинуть исключение, если при создании книги найдена только часть жанров")
    void shouldThrowWhileInsertIfSomeGenresNotFound() {
        assertThatThrownBy(() -> bookService.insert("Title", "1", Set.of("1", NON_EXISTING_ID)))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessageContaining("One or all genres with ids")
                .hasMessageContaining(NON_EXISTING_ID);
    }

    @Test
    @DisplayName("должен кинуть исключение при обновлении книги с несуществующим жанром")
    void shouldThrowWhileUpdateIfGenreNotFound() {
        var bookId = "1";

        assertThat(bookRepository.findById(bookId)).isNotEmpty();

        assertThatThrownBy(() -> bookService.update(bookId, "Title", "1", Set.of(NON_EXISTING_ID)))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessage("One or all genres with ids %s not found".formatted(Set.of(NON_EXISTING_ID)));
    }

    @Test
    @DisplayName("должен удалить существующую книгу")
    void shouldDeleteBook() {
        var bookId = "1";

        assertThat(bookRepository.findById(bookId)).isNotEmpty();

        bookService.deleteById(bookId);

        assertThat(bookRepository.findById(bookId)).isEmpty();
    }

    @Test
    @DisplayName("должен удалить комментарии вместе с книгой")
    void shouldDeleteCommentsWithBook() {
        var bookId = "1";

        assertThat(commentRepository.findAllByBookId(bookId)).isNotEmpty();

        bookService.deleteById(bookId);

        assertThat(bookRepository.findById(bookId)).isEmpty();
        assertThat(commentRepository.findAllByBookId(bookId)).isEmpty();
    }
}
