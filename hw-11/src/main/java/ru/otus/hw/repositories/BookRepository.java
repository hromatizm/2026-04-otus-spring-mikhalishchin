package ru.otus.hw.repositories;

import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import ru.otus.hw.models.Book;
import ru.otus.hw.models.BookDetails;

interface BookRepositoryCustom {
    Flux<BookDetails> findAllWithAuthorAndGenres();
    Mono<BookDetails> findByIdWithAuthorAndGenres(Long id);
}

public interface BookRepository
        extends ReactiveCrudRepository<Book, Long>, BookRepositoryCustom {
}
