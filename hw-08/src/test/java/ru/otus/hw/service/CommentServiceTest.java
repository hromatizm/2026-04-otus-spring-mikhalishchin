package ru.otus.hw.service;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Import;
import ru.otus.hw.exceptions.EntityNotFoundException;
import ru.otus.hw.models.Comment;
import ru.otus.hw.services.CommentService;
import ru.otus.hw.services.CommentServiceImpl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("Сервис для работы с комментариями")
@Import(CommentServiceImpl.class)
public class CommentServiceTest extends AbstractServiceTest {

    private final static String NON_EXISTING_ID = "100";

    @Autowired
    private CommentService commentService;

    @DisplayName("должен загружать комментарий по id")
    @ParameterizedTest
    @MethodSource("getDbComments")
    void shouldReturnCorrectCommentById(Comment expectedComment) {
        var actualComment = commentService.findById(expectedComment.getId())
                .orElseThrow();

        assertThat(actualComment)
                .isEqualTo(expectedComment)
                .usingRecursiveComparison();
    }

    @DisplayName("должен загружать комментарии книги")
    @ParameterizedTest
    @ValueSource(strings = {"1", "2", "3"})
    void shouldReturnCorrectCommentsByBookId(String bookId) {
        var actualComments = commentService.findByBookId(bookId);

        var expectedComments = getDbComments().stream()
                .filter(comment -> comment.getBookId().equals(bookId))
                .toList();

        assertThat(actualComments)
                .containsExactlyInAnyOrderElementsOf(expectedComments)
                .usingRecursiveComparison();
    }

    @DisplayName("должен выбрасывать исключение при обновлении отсутствующего комментария")
    @Test
    void shouldThrowIfUpdatedCommentNotFound() {
        assertThatThrownBy(() -> commentService.update(NON_EXISTING_ID, "Updated comment"))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessage(
                        "Comment with id %s not found".formatted(NON_EXISTING_ID)
                );
    }
}