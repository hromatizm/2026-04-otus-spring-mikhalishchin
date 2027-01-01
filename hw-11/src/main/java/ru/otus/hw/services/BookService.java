package ru.otus.hw.services;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import ru.otus.hw.models.BookDetails;

import java.util.List;
import java.util.Optional;
import java.util.Set;

public interface BookService {
    Mono<BookDetails> findById(long id);

    Flux<BookDetails> findAll();

    Mono<BookDetails> insert(String title, long authorId, Set<Long> genresIds);

    Mono<BookDetails> update(long id, String title, long authorId, Set<Long> genresIds);

    Mono<Void> deleteById(long id);
}
