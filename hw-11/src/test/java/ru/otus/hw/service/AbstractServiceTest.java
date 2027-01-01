package ru.otus.hw.service;

import org.springframework.boot.test.autoconfigure.data.r2dbc.DataR2dbcTest;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import ru.otus.hw.models.Author;
import ru.otus.hw.models.BookDetails;
import ru.otus.hw.models.Comment;
import ru.otus.hw.models.Genre;

import java.util.List;

@DataR2dbcTest
@Transactional(propagation = Propagation.NOT_SUPPORTED)
public class AbstractServiceTest {

    private final static Author author1 = new Author(1L, "Author_1");
    private final static Author author2 = new Author(2L, "Author_2");
    private final static Author author3 = new Author(3L, "Author_3");

    private final static List<Author> allAuthors = List.of(author1, author2, author3);

    private final static Genre genre1 = new Genre(1L, "Genre_1");
    private final static Genre genre2 = new Genre(2L, "Genre_2");
    private final static Genre genre3 = new Genre(3L, "Genre_3");
    private final static Genre genre4 = new Genre(4L, "Genre_4");
    private final static Genre genre5 = new Genre(5L, "Genre_5");
    private final static Genre genre6 = new Genre(6L, "Genre_6");

    protected static List<Genre> allGenres = List.of(genre1, genre2, genre3, genre4, genre5, genre6);

    private final static BookDetails book1 = new BookDetails(1L, "BookTitle_1", author1, List.of(genre1, genre2));
    private final static BookDetails book2 = new BookDetails(2L, "BookTitle_2", author2, List.of(genre3, genre4));
    private final static BookDetails book3 = new BookDetails(3L, "BookTitle_3", author3, List.of(genre5, genre6));

    private final static List<BookDetails> allBooks = List.of(book1, book2, book3);

    private final static Comment comment1 = new Comment(1L, "Comment_1_1", book1.id());
    private final static Comment comment2 = new Comment(2L, "Comment_1_2", book2.id());
    private final static Comment comment3 = new Comment(3L, "Comment_2_2", book2.id());
    private final static Comment comment4 = new Comment(4L, "Comment_1_3", book3.id());
    private final static Comment comment5 = new Comment(5L, "Comment_2_3", book3.id());
    private final static Comment comment6 = new Comment(6L, "Comment_3_3", book3.id());

    private final static List<Comment> allComments = List.of(comment1, comment2, comment3, comment4, comment5, comment6);

    protected static List<Author> getDbAuthors() {
        return allAuthors;
    }

    protected static List<Genre> getDbGenres() {
        return allGenres;
    }

    protected static List<BookDetails> getDbBooks() {
        return allBooks;
    }

    protected static List<Comment> getDbComments() {
        return allComments;
    }
}
