package ru.otus.hw.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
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
import java.util.Optional;
import java.util.Set;
import java.util.stream.Stream;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@DisplayName("Контроллер книг")
@WebMvcTest(BookController.class)
class BookControllerTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private ObjectMapper objectMapper;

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

    @Nested
    @DisplayName("Создание")
    class CreateTests {

        @Test
        @DisplayName("должен создавать книгу и возвращать 201 Created")
        void createReturnsCreatedBook() throws Exception {
            var request = new BookRequestDto("T", 1L, List.of(1L, 2L));
            var book = getBook();
            var dto = getBookDto();

            when(bookService.insert("T", 1L, Set.of(1L, 2L))).thenReturn(book);
            when(bookConverter.toDto(book)).thenReturn(dto);

            mvc.perform(post("/api/v1/books")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.id").value(10))
                    .andExpect(jsonPath("$.title").value("Title"));

            verify(bookService).insert("T", 1L, Set.of(1L, 2L));
        }

        @ParameterizedTest
        @MethodSource("invalidBookRequests")
        @DisplayName("должен возвращать 400 Bad Request при невалидном поле")
        void createReturnsBadRequestWhenFieldInvalid(BookRequestDto request, String expectedMessage) throws Exception {
            mvc.perform(post("/api/v1/books")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.status").value(400))
                    .andExpect(jsonPath("$.message").value(expectedMessage));

            verifyNoInteractions(bookService);
        }

        static Stream<Arguments> invalidBookRequests() {
            return Stream.of(
                    Arguments.of(new BookRequestDto(" ", 1L, List.of(1L)), "title: Title must not be blank"),
                    Arguments.of(new BookRequestDto("Title", null, List.of(1L)), "authorId: Author id must not be null"),
                    Arguments.of(new BookRequestDto("Title", 1L, List.of()), "genreIds: Genres must not be empty")
            );
        }
    }

    @Nested
    @DisplayName("Чтение")
    class ReadTests {

        @Test
        @DisplayName("должен возвращать список всех книг")
        void findAllReturnsBooks() throws Exception {
            var book = getBook();
            var dto = getBookDto();

            when(bookService.findAll()).thenReturn(List.of(book));
            when(bookConverter.toDtoList(List.of(book))).thenReturn(List.of(dto));

            mvc.perform(get("/api/v1/books"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$[0].id").value(10))
                    .andExpect(jsonPath("$[0].title").value("Title"));
        }

        @Test
        @DisplayName("должен возвращать книгу с комментариями")
        void findReturnsBookWithComments() throws Exception {
            var book = getBook();
            var dto = new BookWithCommentsDto(10L, "Title", new AuthorDto(1L, "Author"),
                    List.of(new GenreDto(2L, "Genre")), List.of());

            when(bookService.findById(10L)).thenReturn(Optional.of(book));
            when(commentService.findByBookId(10L)).thenReturn(List.of());
            when(commentConverter.toDtoList(List.of())).thenReturn(List.of());
            when(bookConverter.toDto(book, List.of())).thenReturn(dto);

            mvc.perform(get("/api/v1/books/10"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.id").value(10))
                    .andExpect(jsonPath("$.title").value("Title"))
                    .andExpect(jsonPath("$.comments").isArray());
        }

        @Test
        @DisplayName("должен возвращать 404, если книга не найдена")
        void findReturnsNotFoundWhenBookNotFound() throws Exception {
            when(bookService.findById(99L)).thenReturn(Optional.empty());

            mvc.perform(get("/api/v1/books/99"))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.message").exists());
        }
    }

    @Nested
    @DisplayName("Редактирование")
    class UpdateTests {

        @Test
        @DisplayName("должен обновлять книгу и возвращать 200 OK")
        void updateReturnsUpdatedBook() throws Exception {
            var request = new BookRequestDto("New", 1L, List.of(3L));
            var book = getBook();
            var dto = new BookDto(10L, "New", new AuthorDto(1L, "Author"), List.of(new GenreDto(3L, "Genre")));

            when(bookService.update(10L, "New", 1L, Set.of(3L))).thenReturn(book);
            when(bookConverter.toDto(book)).thenReturn(dto);

            mvc.perform(put("/api/v1/books/10")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.id").value(10))
                    .andExpect(jsonPath("$.title").value("New"));

            verify(bookService).update(10L, "New", 1L, Set.of(3L));
        }

        @ParameterizedTest
        @MethodSource("invalidBookRequests")
        @DisplayName("должен возвращать 400 Bad Request при невалидном поле")
        void createReturnsBadRequestWhenFieldInvalid(BookRequestDto request, String expectedMessage) throws Exception {
            mvc.perform(put("/api/v1/books/10")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.status").value(400))
                    .andExpect(jsonPath("$.message").value(expectedMessage));

            verifyNoInteractions(bookService);
        }

        static Stream<Arguments> invalidBookRequests() {
            return Stream.of(
                    Arguments.of(new BookRequestDto(" ", 1L, List.of(1L)), "title: Title must not be blank"),
                    Arguments.of(new BookRequestDto("Title", null, List.of(1L)), "authorId: Author id must not be null"),
                    Arguments.of(new BookRequestDto("Title", 1L, List.of()), "genreIds: Genres must not be empty")
            );
        }
    }

    @Nested
    @DisplayName("Удаление")
    class DeleteTests {

        @Test
        @DisplayName("должен удалять книгу и возвращать 204 No Content")
        void deleteReturnsNoContent() throws Exception {
            mvc.perform(delete("/api/v1/books/10"))
                    .andExpect(status().isNoContent());

            verify(bookService).deleteById(10L);
        }
    }
}