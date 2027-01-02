package ru.otus.hw.service;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Import;
import org.springframework.test.annotation.DirtiesContext;
import reactor.test.StepVerifier;
import ru.otus.hw.exceptions.EntityNotFoundException;
import ru.otus.hw.models.Comment;
import ru.otus.hw.repositories.CommentRepository;
import ru.otus.hw.services.CommentService;
import ru.otus.hw.services.CommentServiceImpl;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("Сервис для работы с комментариями")
@Import(CommentServiceImpl.class)
public class CommentServiceTest extends AbstractServiceTest {

    private static final long NON_EXISTING_ID = 100L;

    @Autowired
    private CommentRepository commentRepository;

    @Autowired
    private CommentService commentService;

    @Test
    @DirtiesContext(methodMode = DirtiesContext.MethodMode.AFTER_METHOD)
    @DisplayName("должен создать новый комментарий")
    void shouldCreateComment() {
        var bookId = 1L;
        var commentText = "New comment text";

        var created = commentService.insert(bookId, commentText).block();

        assertThat(created).isNotNull();
        assertThat(created.id()).isNotNull();

        StepVerifier.create(commentRepository.findById(created.id()))
                .assertNext(actual -> {
                    assertThat(actual.bookId()).isEqualTo(bookId);
                    assertThat(actual.text()).isEqualTo(commentText);
                })
                .verifyComplete();
    }

    @Test
    @DisplayName("должен выбрасывать исключение при создании комментария для несуществующей книги")
    void shouldThrowIfBookNotFound() {
        StepVerifier.create(commentService.insert(NON_EXISTING_ID, "Comment"))
                .expectErrorSatisfies(e -> assertThat(e)
                        .isInstanceOf(EntityNotFoundException.class)
                        .hasMessage("Book with id %d not found".formatted(NON_EXISTING_ID)))
                .verify();
    }

    @DisplayName("должен находить комментарий по id")
    @ParameterizedTest
    @MethodSource("getDbComments")
    void shouldFindCommentById(Comment expectedComment) {
        StepVerifier.create(commentService.findById(expectedComment.id()))
                .expectNext(expectedComment)
                .verifyComplete();
    }

    @DisplayName("должен находить комментарии книги")
    @ParameterizedTest
    @ValueSource(longs = {1, 2, 3})
    void shouldFindCommentsByBookId(long bookId) {
        var expected = getDbComments().stream()
                .filter(c -> c.bookId().equals(bookId))
                .toList();

        StepVerifier.create(commentService.findByBookId(bookId).collectList())
                .assertNext(actual -> assertThat(actual)
                        .containsExactlyInAnyOrderElementsOf(expected))
                .verifyComplete();
    }

    @Test
    @DirtiesContext(methodMode = DirtiesContext.MethodMode.AFTER_METHOD)
    @DisplayName("должен обновить существующий комментарий")
    void shouldUpdateComment() {
        var existing = getDbComments().get(0);
        var newText = "Updated comment text";

        assertThat(existing.text()).isNotEqualTo(newText);

        StepVerifier.create(commentService.update(existing.id(), newText))
                .assertNext(updated -> assertThat(updated.id()).isEqualTo(existing.id()))
                .verifyComplete();

        StepVerifier.create(commentRepository.findById(existing.id()))
                .assertNext(actual -> {
                    assertThat(actual.text()).isEqualTo(newText);
                    assertThat(actual.bookId()).isEqualTo(existing.bookId());
                })
                .verifyComplete();
    }

    @Test
    @DirtiesContext(methodMode = DirtiesContext.MethodMode.AFTER_METHOD)
    @DisplayName("должен удалить существующий комментарий")
    void shouldDeleteComment() {
        var commentId = getDbComments().get(0).id();

        StepVerifier.create(commentRepository.findById(commentId))
                .expectNextCount(1)
                .verifyComplete();

        StepVerifier.create(commentService.deleteById(commentId))
                .verifyComplete();

        StepVerifier.create(commentRepository.findById(commentId))
                .verifyComplete();
    }

    @Test
    @DisplayName("должен выбрасывать исключение при обновлении отсутствующего комментария")
    void shouldThrowIfUpdatedCommentNotFound() {
        StepVerifier.create(commentService.update(NON_EXISTING_ID, "Updated comment"))
                .expectErrorSatisfies(e -> assertThat(e)
                        .isInstanceOf(EntityNotFoundException.class)
                        .hasMessage("Comment with id %d not found".formatted(NON_EXISTING_ID)))
                .verify();
    }
}