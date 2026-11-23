package ru.otus.hw.service;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Import;
import ru.otus.hw.exceptions.EntityNotFoundException;
import ru.otus.hw.models.Book;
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
    private BookService bookService;

    @ParameterizedTest
    @MethodSource("getDbBooks")
    @DisplayName("должен загружать книгу по id")
    void shouldReturnCorrectBookById(Book expectedBook) {
        var actualBook = bookService.findById(expectedBook.getId())
                .orElseThrow();

        assertThat(actualBook)
                .isEqualTo(expectedBook)
                .usingRecursiveComparison();
    }

    @Test
    @DisplayName("должен загружать список всех книг с авторами и жанрами")
    void shouldReturnCorrectBooksList() {
        var dbBooks = getDbBooks();
        var actualBooks = bookService.findAll();

        assertThat(actualBooks)
                .containsExactlyInAnyOrderElementsOf(dbBooks)
                .usingRecursiveComparison();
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
}
