package ru.otus.hw.controller;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.reactive.WebFluxTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.reactive.server.WebTestClient;
import reactor.core.publisher.Flux;
import ru.otus.hw.controllers.AuthorController;
import ru.otus.hw.converters.AuthorConverter;
import ru.otus.hw.dto.AuthorDto;
import ru.otus.hw.models.Author;
import ru.otus.hw.services.AuthorService;

import static org.mockito.Mockito.when;

@DisplayName("Контроллер авторов")
@WebFluxTest(AuthorController.class)
class AuthorControllerTest {

    @Autowired
    private WebTestClient client;

    @MockitoBean
    private AuthorService authorService;

    @MockitoBean
    private AuthorConverter authorConverter;

    @Test
    @DisplayName("должен возвращать список всех авторов")
    void findAllReturnsAuthors() {
        var author = new Author(1L, "Author");
        var dto = new AuthorDto(1L, "Author");

        when(authorService.findAll()).thenReturn(Flux.just(author));
        when(authorConverter.toDto(author)).thenReturn(dto);

        client.get().uri("/api/v1/authors")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$[0].id").isEqualTo(1)
                .jsonPath("$[0].fullName").isEqualTo("Author");
    }
}