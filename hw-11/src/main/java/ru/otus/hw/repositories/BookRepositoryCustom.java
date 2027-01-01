package ru.otus.hw.repositories;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import ru.otus.hw.models.BookDetails;

interface BookRepositoryCustom {
    Flux<BookDetails> findAllWithAuthorAndGenres();

    Mono<BookDetails> findByIdWithAuthorAndGenres(Long id);
}
