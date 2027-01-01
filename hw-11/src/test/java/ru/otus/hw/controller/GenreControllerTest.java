package ru.otus.hw.controller;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.reactive.WebFluxTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.reactive.server.WebTestClient;
import reactor.core.publisher.Flux;
import ru.otus.hw.controllers.GenreController;
import ru.otus.hw.converters.GenreConverter;
import ru.otus.hw.dto.GenreDto;
import ru.otus.hw.models.Genre;
import ru.otus.hw.services.GenreService;

import static org.mockito.Mockito.when;

@DisplayName("Контроллер жанров")
@WebFluxTest(GenreController.class)
class GenreControllerTest {

    @Autowired
    private WebTestClient client;

    @MockitoBean
    private GenreService genreService;

    @MockitoBean
    private GenreConverter genreConverter;

    @Test
    @DisplayName("должен возвращать список всех жанров")
    void findAllReturnsGenres() {
        var genre = new Genre(1L, "Genre");
        var dto = new GenreDto(1L, "Genre");

        when(genreService.findAll()).thenReturn(Flux.just(genre));
        when(genreConverter.toDto(genre)).thenReturn(dto);

        client.get().uri("/api/v1/genres")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$[0].id").isEqualTo(1)
                .jsonPath("$[0].name").isEqualTo("Genre");
    }
}