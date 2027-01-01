package ru.otus.hw.controller;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.reactive.WebFluxTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.reactive.server.WebTestClient;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import ru.otus.hw.controllers.BookController;
import ru.otus.hw.converters.BookConverter;
import ru.otus.hw.converters.CommentConverter;
import ru.otus.hw.dto.AuthorDto;
import ru.otus.hw.dto.BookDto;
import ru.otus.hw.dto.BookRequestDto;
import ru.otus.hw.dto.BookWithCommentsDto;
import ru.otus.hw.dto.GenreDto;
import ru.otus.hw.models.Author;
import ru.otus.hw.models.BookDetails;
import ru.otus.hw.models.Genre;
import ru.otus.hw.services.BookService;
import ru.otus.hw.services.CommentService;

import java.util.List;
import java.util.Set;
import java.util.stream.Stream;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@DisplayName("Контроллер книг")
@WebFluxTest(BookController.class)
class BookControllerTest {

    @Autowired
    private WebTestClient client;

    @MockitoBean
    private BookService bookService;

    @MockitoBean
    private BookConverter bookConverter;

    @MockitoBean
    private CommentService commentService;

    @MockitoBean
    private CommentConverter commentConverter;

    private BookDetails getBook() {
        Author author = new Author(1L, "Author");
        Genre genre = new Genre(2L, "Genre");
        return new BookDetails(10L, "Title", author, List.of(genre));
    }

    private BookDto getBookDto() {
        return new BookDto(10L, "Title", new AuthorDto(1L, "Author"), List.of(new GenreDto(2L, "Genre")));
    }

    static Stream<Arguments> invalidBookRequests() {
        return Stream.of(
                Arguments.of(new BookRequestDto(" ", 1L, List.of(1L)), "title: Title must not be blank"),
                Arguments.of(new BookRequestDto("Title", null, List.of(1L)), "authorId: Author id must not be null"),
                Arguments.of(new BookRequestDto("Title", 1L, List.of()), "genreIds: Genres must not be empty")
        );
    }

    @Nested
    @DisplayName("Создание")
    class CreateTests {

        @Test
        @DisplayName("должен создавать книгу и возвращать 201 Created")
        void createReturnsCreatedBook() {
            var request = new BookRequestDto("T", 1L, List.of(1L, 2L));
            var book = getBook();

            when(bookService.insert("T", 1L, Set.of(1L, 2L))).thenReturn(Mono.just(book));
            when(bookConverter.toDto(book)).thenReturn(getBookDto());

            client.post().uri("/api/v1/books")
                    .bodyValue(request)
                    .exchange()
                    .expectStatus().isCreated()
                    .expectBody()
                    .jsonPath("$.id").isEqualTo(10)
                    .jsonPath("$.title").isEqualTo("Title");

            verify(bookService).insert("T", 1L, Set.of(1L, 2L));
        }

        @ParameterizedTest
        @MethodSource("ru.otus.hw.controller.BookControllerTest#invalidBookRequests")
        @DisplayName("должен возвращать 400 Bad Request при невалидном поле")
        void createReturnsBadRequestWhenFieldInvalid(BookRequestDto request, String expectedMessage) {
            client.post().uri("/api/v1/books")
                    .bodyValue(request)
                    .exchange()
                    .expectStatus().isBadRequest()
                    .expectBody()
                    .jsonPath("$.status").isEqualTo(400)
                    .jsonPath("$.message").isEqualTo(expectedMessage);

            verifyNoInteractions(bookService);
        }
    }

    @Nested
    @DisplayName("Чтение")
    class ReadTests {

        @Test
        @DisplayName("должен возвращать список всех книг")
        void findAllReturnsBooks() {
            var book = getBook();

            when(bookService.findAll()).thenReturn(Flux.just(book));
            when(bookConverter.toDto(book)).thenReturn(getBookDto());

            client.get().uri("/api/v1/books")
                    .exchange()
                    .expectStatus().isOk()
                    .expectBody()
                    .jsonPath("$[0].id").isEqualTo(10)
                    .jsonPath("$[0].title").isEqualTo("Title");
        }

        @Test
        @DisplayName("должен возвращать книгу с комментариями")
        void findReturnsBookWithComments() {
            var book = getBook();
            var dto = new BookWithCommentsDto(10L, "Title", new AuthorDto(1L, "Author"),
                    List.of(new GenreDto(2L, "Genre")), List.of());

            when(bookService.findById(10L)).thenReturn(Mono.just(book));
            when(commentService.findByBookId(10L)).thenReturn(Flux.empty());
            when(bookConverter.toDto(book, List.of())).thenReturn(dto);

            client.get().uri("/api/v1/books/10")
                    .exchange()
                    .expectStatus().isOk()
                    .expectBody()
                    .jsonPath("$.id").isEqualTo(10)
                    .jsonPath("$.title").isEqualTo("Title")
                    .jsonPath("$.comments").isArray();
        }

        @Test
        @DisplayName("должен возвращать 404, если книга не найдена")
        void findReturnsNotFoundWhenBookNotFound() {
            when(bookService.findById(99L)).thenReturn(Mono.empty());

            client.get().uri("/api/v1/books/99")
                    .exchange()
                    .expectStatus().isNotFound()
                    .expectBody()
                    .jsonPath("$.message").exists();
        }
    }

    @Nested
    @DisplayName("Редактирование")
    class UpdateTests {

        @Test
        @DisplayName("должен обновлять книгу и возвращать 200 OK")
        void updateReturnsUpdatedBook() {
            var request = new BookRequestDto("New", 1L, List.of(3L));
            var book = getBook();
            var dto = new BookDto(10L, "New", new AuthorDto(1L, "Author"), List.of(new GenreDto(3L, "Genre")));

            when(bookService.update(10L, "New", 1L, Set.of(3L))).thenReturn(Mono.just(book));
            when(bookConverter.toDto(book)).thenReturn(dto);

            client.put().uri("/api/v1/books/10")
                    .bodyValue(request)
                    .exchange()
                    .expectStatus().isOk()
                    .expectBody()
                    .jsonPath("$.id").isEqualTo(10)
                    .jsonPath("$.title").isEqualTo("New");

            verify(bookService).update(10L, "New", 1L, Set.of(3L));
        }

        @ParameterizedTest
        @MethodSource("ru.otus.hw.controller.BookControllerTest#invalidBookRequests")
        @DisplayName("должен возвращать 400 Bad Request при невалидном поле")
        void updateReturnsBadRequestWhenFieldInvalid(BookRequestDto request, String expectedMessage) {
            client.put().uri("/api/v1/books/10")
                    .bodyValue(request)
                    .exchange()
                    .expectStatus().isBadRequest()
                    .expectBody()
                    .jsonPath("$.status").isEqualTo(400)
                    .jsonPath("$.message").isEqualTo(expectedMessage);

            verifyNoInteractions(bookService);
        }
    }

    @Nested
    @DisplayName("Удаление")
    class DeleteTests {

        @Test
        @DisplayName("должен удалять книгу и возвращать 204 No Content")
        void deleteReturnsNoContent() {
            when(bookService.deleteById(10L)).thenReturn(Mono.empty());

            client.delete().uri("/api/v1/books/10")
                    .exchange()
                    .expectStatus().isNoContent();

            verify(bookService).deleteById(10L);
        }
    }
}