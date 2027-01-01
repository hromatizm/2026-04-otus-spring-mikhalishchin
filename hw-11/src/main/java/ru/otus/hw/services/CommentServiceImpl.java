package ru.otus.hw.services;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import ru.otus.hw.exceptions.EntityNotFoundException;
import ru.otus.hw.models.Comment;
import ru.otus.hw.repositories.BookRepository;
import ru.otus.hw.repositories.CommentRepository;

@RequiredArgsConstructor
@Service
public class CommentServiceImpl implements CommentService {

    private final BookRepository bookRepository;

    private final CommentRepository commentRepository;

    @Override
    @Transactional(readOnly = true)
    public Mono<Comment> findById(long id) {
        return commentRepository.findById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public Flux<Comment> findByBookId(long bookId) {
        return commentRepository.findAllByBookId(bookId);
    }

    @Override
    @Transactional
    public Mono<Comment> insert(long bookId, String text) {
        return bookRepository.existsById(bookId)
                .filter(Boolean::booleanValue)
                .switchIfEmpty(Mono.error(() ->
                        new EntityNotFoundException("Book with id %d not found".formatted(bookId))))
                .then(commentRepository.save(
                        new Comment(text, bookId)
                ));
    }

    @Override
    @Transactional
    public Mono<Comment> update(long id, String text) {
        return commentRepository.findById(id)
                .switchIfEmpty(Mono.error(() ->
                        new EntityNotFoundException("Comment with id %d not found".formatted(id))))
                .flatMap(c -> commentRepository.save(
                        new Comment(c.id(), text, c.bookId())
                ));
    }

    @Override
    @Transactional
    public Mono<Void> deleteById(long id) {
        return commentRepository.deleteById(id);
    }
}