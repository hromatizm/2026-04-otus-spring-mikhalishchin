package ru.otus.hw.services;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import ru.otus.hw.exceptions.EntityNotFoundException;
import ru.otus.hw.models.Book;
import ru.otus.hw.models.BookDetails;
import ru.otus.hw.models.BookGenre;
import ru.otus.hw.repositories.AuthorRepository;
import ru.otus.hw.repositories.BookGenreRepository;
import ru.otus.hw.repositories.BookRepository;
import ru.otus.hw.repositories.CommentRepository;
import ru.otus.hw.repositories.GenreRepository;

import java.util.Set;

@RequiredArgsConstructor
@Service
public class BookServiceImpl implements BookService {

    private final AuthorRepository authorRepository;
    private final BookGenreRepository bookGenreRepository;
    private final BookRepository bookRepository;
    private final CommentRepository commentRepository;
    private final GenreRepository genreRepository;

    @Override
    @Transactional(readOnly = true)
    public Mono<BookDetails> findById(long id) {
        return bookRepository.findByIdWithAuthorAndGenres(id);
    }

    @Override
    @Transactional(readOnly = true)
    public Flux<BookDetails> findAll() {
        return bookRepository.findAllWithAuthorAndGenres();
    }

    @Override
    @Transactional
    public Mono<BookDetails> insert(String title, long authorId, Set<Long> genresIds) {
        return validate(authorId, genresIds)
                .then(bookRepository.save(
                        new Book(title, authorId))
                )
                .flatMap(saved -> saveGenres(saved.id(), genresIds).thenReturn(saved.id()))
                .flatMap(bookRepository::findByIdWithAuthorAndGenres);
    }

    @Override
    @Transactional
    public Mono<BookDetails> update(long id, String title, long authorId, Set<Long> genresIds) {
        return bookRepository.findById(id)
                .switchIfEmpty(Mono.error(() ->
                        new EntityNotFoundException("Book with id %d not found".formatted(id))))
                .then(validate(authorId, genresIds))
                .then(bookRepository.save(
                        new Book(id, title, authorId)
                ))
                .then(bookGenreRepository.deleteAllByBookId(id))
                .then(saveGenres(id, genresIds))
                .then(bookRepository.findByIdWithAuthorAndGenres(id));
    }

    @Override
    @Transactional
    public Mono<Void> deleteById(long id) {
        return commentRepository.deleteAllByBookId(id)
                .then(bookGenreRepository.deleteAllByBookId(id))
                .then(bookRepository.deleteById(id));
    }

    private Mono<Void> validate(long authorId, Set<Long> genresIds) {
        if (genresIds == null || genresIds.isEmpty()) {
            return Mono.error(new IllegalArgumentException("Genres ids must not be null"));
        }
        Mono<Void> author = authorRepository.existsById(authorId)
                .filter(Boolean::booleanValue)
                .switchIfEmpty(Mono.error(() ->
                        new EntityNotFoundException("Author with id %d not found".formatted(authorId))))
                .then();
        Mono<Void> genres = genreRepository.findAllById(genresIds).count()
                .filter(count -> count == genresIds.size())
                .switchIfEmpty(Mono.error(() ->
                        new EntityNotFoundException("One or all genres with ids %s not found".formatted(genresIds))))
                .then();
        return author.then(genres);
    }

    private Mono<Void> saveGenres(long bookId, Set<Long> genresIds) {
        return bookGenreRepository
                .saveAll(genresIds.stream().map(g -> new BookGenre(bookId, g)).toList())
                .then();
    }
}
