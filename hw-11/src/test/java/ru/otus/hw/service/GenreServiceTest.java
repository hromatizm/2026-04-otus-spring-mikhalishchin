package ru.otus.hw.service;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Import;
import reactor.test.StepVerifier;
import ru.otus.hw.services.GenreService;
import ru.otus.hw.services.GenreServiceImpl;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("Сервис для работы с жанрами")
@Import(GenreServiceImpl.class)
public class GenreServiceTest extends AbstractServiceTest {

    @Autowired
    private GenreService genreService;

    @Test
    @DisplayName("должен найти список всех жанров")
    void shouldFindAllGenreList() {
        var dbGenres = getDbGenres();

        StepVerifier.create(genreService.findAll().collectList())
                .assertNext(actual -> assertThat(actual)
                        .usingRecursiveFieldByFieldElementComparator()
                        .containsExactlyInAnyOrderElementsOf(dbGenres))
                .verifyComplete();
    }

    @Test
    @DisplayName("должен найти список жанров по их идентификаторам")
    void shouldFindGenreListByIds() {
        var ids = Set.of(1L, 2L);
        var expected = getDbGenres().stream()
                .filter(g -> ids.contains(g.id()))
                .toList();

        StepVerifier.create(genreService.findAllByIds(ids).collectList())
                .assertNext(actual -> assertThat(actual)
                        .usingRecursiveFieldByFieldElementComparator()
                        .containsExactlyInAnyOrderElementsOf(expected))
                .verifyComplete();
    }
}