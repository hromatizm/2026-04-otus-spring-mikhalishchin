package ru.otus.hw.controller;

import jakarta.servlet.ServletException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import ru.otus.hw.controllers.BookController;
import ru.otus.hw.exceptions.EntityNotFoundException;
import ru.otus.hw.models.Author;
import ru.otus.hw.models.Book;
import ru.otus.hw.models.Genre;
import ru.otus.hw.services.AuthorService;
import ru.otus.hw.services.BookService;
import ru.otus.hw.services.CommentService;
import ru.otus.hw.services.GenreService;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@DisplayName("Контроллер книг")
@WebMvcTest(BookController.class)
class BookControllerTest {

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private BookService bookService;

    @MockitoBean
    private AuthorService authorService;

    @MockitoBean
    private GenreService genreService;

    @MockitoBean
    private CommentService commentService;

    private Book getBook() {
        Author author = new Author(1L, "Author");
        Genre genre = new Genre(2L, "Genre");
        return new Book(10L, "Title", author, List.of(genre));
    }

    @Nested
    @DisplayName("Создание")
    class CreateTests {

        @Test
        @DisplayName("должен показывать пустую форму со списками авторов и жанров")
        void createPageShowsEmptyForm() throws Exception {
            when(authorService.findAll()).thenReturn(List.of());
            when(genreService.findAll()).thenReturn(List.of());

            mvc.perform(get("/books/create"))
                    .andExpect(status().isOk())
                    .andExpect(view().name("books/create"))
                    .andExpect(model().attributeExists("dto", "authors", "genres"));
        }

        @Test
        @DisplayName("должен создавать книгу и перенаправлять на список книг")
        void createRedirectsAndCallsService() throws Exception {
            mvc.perform(post("/books/create")
                            .param("title", "T")
                            .param("authorId", "1")
                            .param("genreIds", "1", "2"))
                    .andExpect(status().is3xxRedirection())
                    .andExpect(redirectedUrl("/books"));

            verify(bookService).insert("T", 1L, Set.of(1L, 2L));
        }
    }

    @Nested
    @DisplayName("Чтение")
    class ReadTests {

        @Test
        @DisplayName("должен перенаправлять с главной страницы на список книг")
        void indexRedirectsToBooks() throws Exception {
            mvc.perform(get("/"))
                    .andExpect(status().is3xxRedirection())
                    .andExpect(redirectedUrl("/books"));
        }

        @Test
        @DisplayName("должен показывать список всех книг")
        void listShowsBooks() throws Exception {
            when(bookService.findAll()).thenReturn(List.of());

            mvc.perform(get("/books"))
                    .andExpect(status().isOk())
                    .andExpect(view().name("books/list"))
                    .andExpect(model().attributeExists("books"));
        }

        @Test
        @DisplayName("должен показывать страницу книги с её комментариями")
        void bookPageShowsBookAndComments() throws Exception {
            when(bookService.findById(10L)).thenReturn(Optional.of(getBook()));
            when(commentService.findByBookId(10L)).thenReturn(List.of());

            mvc.perform(get("/books/10"))
                    .andExpect(status().isOk())
                    .andExpect(view().name("books/view"))
                    .andExpect(model().attributeExists("book", "comments"));
        }

        @Test
        @DisplayName("должен бросать исключение, если книга для страницы не найдена")
        void bookPageThrowsWhenBookNotFound() {
            when(bookService.findById(99L)).thenReturn(Optional.empty());

            ServletException ex = assertThrows(ServletException.class,
                    () -> mvc.perform(get("/books/99")));

            assertInstanceOf(EntityNotFoundException.class, ex.getCause());
        }
    }

    @Nested
    @DisplayName("Редактирование")
    class UpdateTests {

        @Test
        @DisplayName("должен показывать заполненную форму редактирования")
        void editPageShowsFilledForm() throws Exception {
            when(bookService.findById(10L)).thenReturn(Optional.of(getBook()));
            when(authorService.findAll()).thenReturn(List.of());
            when(genreService.findAll()).thenReturn(List.of());

            mvc.perform(get("/books/10/edit"))
                    .andExpect(status().isOk())
                    .andExpect(view().name("books/edit"))
                    .andExpect(model().attributeExists("dto", "bookId", "authors", "genres"));
        }

        @Test
        @DisplayName("должен бросать исключение, если книга для редактирования не найдена")
        void editPageThrowsWhenBookNotFound() {
            when(bookService.findById(99L)).thenReturn(Optional.empty());

            ServletException ex = assertThrows(ServletException.class,
                    () -> mvc.perform(get("/books/99/edit")));

            assertInstanceOf(EntityNotFoundException.class, ex.getCause());
        }

        @Test
        @DisplayName("должен обновлять книгу и перенаправлять на список книг")
        void editRedirectsAndCallsService() throws Exception {
            mvc.perform(post("/books/10/edit")
                            .param("title", "New")
                            .param("authorId", "1")
                            .param("genreIds", "3"))
                    .andExpect(status().is3xxRedirection())
                    .andExpect(redirectedUrl("/books"));

            verify(bookService).update(10L, "New", 1L, Set.of(3L));
        }
    }

    @Nested
    @DisplayName("Удаление")
    class DeleteTests {

        @Test
        @DisplayName("должен удалять книгу и перенаправлять на список книг")
        void deleteRedirectsAndCallsService() throws Exception {
            mvc.perform(post("/books/10/delete"))
                    .andExpect(status().is3xxRedirection())
                    .andExpect(redirectedUrl("/books"));

            verify(bookService).deleteById(10L);
        }
    }
}