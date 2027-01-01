package ru.otus.hw.services;

import ru.otus.hw.models.BookDetails;

import java.util.List;
import java.util.Optional;
import java.util.Set;

public interface BookService {
    Optional<BookDetails> findById(long id);

    List<BookDetails> findAll();

    BookDetails insert(String title, long authorId, Set<Long> genresIds);

    BookDetails update(long id, String title, long authorId, Set<Long> genresIds);

    void deleteById(long id);
}
