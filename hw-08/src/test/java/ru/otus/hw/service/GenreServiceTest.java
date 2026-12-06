package ru.otus.hw.service;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Import;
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
        var actualGenres = genreService.findAll();

        assertThat(actualGenres)
                .containsExactlyInAnyOrderElementsOf(dbGenres)
                .usingRecursiveComparison();
    }

    @Test
    @DisplayName("должен найти список жанров по их идентификаторам")
    void shouldFindGenreListByIds() {
        var ids = Set.of("1", "2");
        var dbGenres = getDbGenres();
        var actualGenres = genreService.findAllByIds(ids);

        assertThat(actualGenres)
                .containsExactlyInAnyOrderElementsOf(dbGenres.stream().filter(g -> ids.contains(g.getId())).toList())
                .usingRecursiveComparison();
    }
}
