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
import ru.otus.hw.repositories.CommentRepository;
import ru.otus.hw.services.CommentService;
import ru.otus.hw.services.CommentServiceImpl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("Сервис для работы с комментариями")
@Import(CommentServiceImpl.class)
public class CommentServiceTest extends AbstractServiceTest {

    private final static String NON_EXISTING_ID = "100";

    @Autowired
    private CommentRepository commentRepository;

    @Autowired
    private CommentService commentService;

    @Test
    @DisplayName("должен создать новый комментарий")
    void shouldCreateComment() {
        var bookId = "1";
        var commentText = "New comment text";

        var createdComment = commentService.insert(bookId, commentText);

        assertThat(createdComment.getId()).isNotNull();

        var actualComment = commentRepository.findById(createdComment.getId()).orElseThrow();
        assertThat(actualComment.getBookId()).isEqualTo(bookId);
        assertThat(actualComment.getText()).isEqualTo(commentText);
    }

    @DisplayName("должен выбрасывать исключение при создании комментария для несуществующей книги")
    @Test
    void shouldThrowIfBookNotFound() {
        assertThatThrownBy(() -> commentService.insert(NON_EXISTING_ID, "Updated comment"))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessage(
                        "Book with id %s not found".formatted(NON_EXISTING_ID)
                );
    }

    @DisplayName("должен находить комментарий по id")
    @ParameterizedTest
    @MethodSource("getDbComments")
    void shouldFindCommentById(Comment expectedComment) {
        var actualComment = commentService.findById(expectedComment.getId())
                .orElseThrow();

        assertThat(actualComment)
                .isEqualTo(expectedComment)
                .usingRecursiveComparison();
    }

    @DisplayName("должен находить комментарии книги")
    @ParameterizedTest
    @ValueSource(strings = {"1", "2", "3"})
    void shouldFindCommentsByBookId(String bookId) {
        var actualComments = commentService.findByBookId(bookId);

        var expectedComments = getDbComments().stream()
                .filter(comment -> comment.getBookId().equals(bookId))
                .toList();

        assertThat(actualComments)
                .containsExactlyInAnyOrderElementsOf(expectedComments)
                .usingRecursiveComparison();
    }

    @Test
    @DisplayName("должен обновить существующий комментарий")
    void shouldUpdateComment() {
        var existingComment = getDbComments().get(0);
        var newText = "Updated comment text";

        assertThat(existingComment.getText()).isNotEqualTo(newText);

        var updatedComment = commentService.update(existingComment.getId(), newText);

        assertThat(updatedComment.getId()).isEqualTo(existingComment.getId());

        var actualComment = commentRepository.findById(existingComment.getId()).orElseThrow();
        assertThat(actualComment.getText()).isEqualTo(newText);
        assertThat(actualComment.getBookId()).isEqualTo(existingComment.getBookId());
    }

    @Test
    @DisplayName("должен удалить существующий комментарий")
    void shouldDeleteComment() {
        var commentId = getDbComments().get(0).getId();

        assertThat(commentRepository.findById(commentId)).isNotEmpty();

        commentService.deleteById(commentId);

        assertThat(commentRepository.findById(commentId)).isEmpty();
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