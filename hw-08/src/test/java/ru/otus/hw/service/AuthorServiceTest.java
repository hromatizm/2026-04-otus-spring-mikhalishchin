package ru.otus.hw.service;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Import;
import ru.otus.hw.models.Author;
import ru.otus.hw.services.AuthorService;
import ru.otus.hw.services.AuthorServiceImpl;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("Сервис для работы с авторами")
@Import(AuthorServiceImpl.class)
public class AuthorServiceTest extends AbstractServiceTest {

    @Autowired
    private AuthorService authorService;

    @ParameterizedTest
    @MethodSource("getDbAuthors")
    @DisplayName("должен найти автора по id")
    void shouldFindBookById(Author expectedAuthor) {
        var actualAuthor = authorService.findById(expectedAuthor.getId())
                .orElseThrow();

        assertThat(actualAuthor)
                .isEqualTo(expectedAuthor)
                .usingRecursiveComparison();
    }

    @Test
    @DisplayName("должен найти список всех авторов")
    void shouldFindAuthorList() {
        var dbAuthors = getDbAuthors();
        var actualAuthors = authorService.findAll();

        assertThat(actualAuthors)
                .containsExactlyInAnyOrderElementsOf(dbAuthors)
                .usingRecursiveComparison();
    }
}
