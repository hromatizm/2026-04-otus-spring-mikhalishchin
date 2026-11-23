package ru.otus.hw.service;

import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.data.mongo.DataMongoTest;
import org.springframework.data.mongodb.core.MongoTemplate;
import ru.otus.hw.models.Author;
import ru.otus.hw.models.Book;
import ru.otus.hw.models.Comment;
import ru.otus.hw.models.Genre;

import java.util.List;

@DataMongoTest
public class AbstractServiceTest {

    @Autowired
    private MongoTemplate mongoTemplate;

    private final static Author author1 = new Author("1", "Author_1");
    private final static Author author2 = new Author("2", "Author_2");
    private final static Author author3 = new Author("3", "Author_3");

    private final static List<Author> allAuthors = List.of(author1, author2, author3);

    private final static Genre genre1 = new Genre("1", "Genre_1");
    private final static Genre genre2 = new Genre("2", "Genre_2");
    private final static Genre genre3 = new Genre("3", "Genre_3");
    private final static Genre genre4 = new Genre("4", "Genre_4");
    private final static Genre genre5 = new Genre("5", "Genre_5");
    private final static Genre genre6 = new Genre("6", "Genre_6");

    protected static List<Genre> allGenres = List.of(genre1, genre2, genre3, genre4, genre5, genre6);

    private final static Book book1 = new Book("1", "BookTitle_1", author1, List.of(genre1, genre2));
    private final static Book book2 = new Book("2", "BookTitle_2", author2, List.of(genre3, genre4));
    private final static Book book3 = new Book("3", "BookTitle_3", author3, List.of(genre5, genre6));

    private final static List<Book> allBooks = List.of(book1, book2, book3);

    private final static Comment comment1 = new Comment("1", "Comment_1_1", book1.getId());
    private final static Comment comment2 = new Comment("2", "Comment_1_2", book2.getId());
    private final static Comment comment3 = new Comment("3", "Comment_2_2", book2.getId());
    private final static Comment comment4 = new Comment("4", "Comment_1_3", book3.getId());
    private final static Comment comment5 = new Comment("5", "Comment_2_3", book3.getId());
    private final static Comment comment6 = new Comment("6", "Comment_3_3", book3.getId());

    private final static List<Comment> allComments = List.of(comment1, comment2, comment3, comment4, comment5, comment6);

    @BeforeEach
    void setUp() {
        mongoTemplate.dropCollection(Book.class);
        mongoTemplate.dropCollection(Author.class);
        mongoTemplate.dropCollection(Genre.class);
        mongoTemplate.dropCollection(Comment.class);

        mongoTemplate.insert(allAuthors, Author.class);
        mongoTemplate.insert(allGenres, Genre.class);
        mongoTemplate.insert(allBooks, Book.class);
        mongoTemplate.insert(allComments, Comment.class);
    }

    protected static List<Author> getDbAuthors() {
        return allAuthors;
    }

    protected static List<Genre> getDbGenres() {
        return allGenres;
    }

    protected static List<Book> getDbBooks() {
        return allBooks;
    }

    protected static List<Comment> getDbComments() {
        return allComments;
    }
}
