package ru.otus.hw.changelog;

import com.github.cloudyrock.mongock.ChangeLog;
import com.github.cloudyrock.mongock.ChangeSet;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.mongodb.core.MongoTemplate;
import ru.otus.hw.models.Author;
import ru.otus.hw.models.Book;
import ru.otus.hw.models.Comment;
import ru.otus.hw.models.Genre;

import java.util.List;

@ChangeLog(order = "001")
public class DatabaseChangelog {

    private final Logger logger = LoggerFactory.getLogger(DatabaseChangelog.class);

    private final Author author1 = new Author("1", "Author_1");

    private final Author author2 = new Author("2", "Author_2");

    private final Author author3 = new Author("3", "Author_3");

    private final Genre genre1 = new Genre("1", "Genre_1");

    private final Genre genre2 = new Genre("2", "Genre_2");

    private final Genre genre3 = new Genre("3", "Genre_3");

    private final Genre genre4 = new Genre("4", "Genre_4");

    private final Genre genre5 = new Genre("5", "Genre_5");

    private final Genre genre6 = new Genre("6", "Genre_6");

    private final Book book1 = new Book("1", "BookTitle_1", author1, List.of(genre1, genre2));

    private final Book book2 = new Book("2", "BookTitle_2", author2, List.of(genre3, genre4));

    private final Book book3 = new Book("3", "BookTitle_3", author3, List.of(genre5, genre6));

    private final Comment comment1 = new Comment("1", "Comment_1_1", book1.getId());

    private final Comment comment2 = new Comment("2", "Comment_1_2", book2.getId());

    private final Comment comment3 = new Comment("3", "Comment_2_2", book2.getId());

    private final Comment comment4 = new Comment("4", "Comment_1_3", book3.getId());

    private final Comment comment5 = new Comment("5", "Comment_2_3", book3.getId());

    private final Comment comment6 = new Comment("6", "Comment_3_3", book3.getId());

    @ChangeSet(order = "002", id = "insertAuthors", author = "dev", runAlways = true)
    public void insertAuthors(MongoTemplate mongoTemplate) {
        mongoTemplate.insert(
                List.of(author1, author2, author3),
                Author.class
        );
    }

    @ChangeSet(order = "003", id = "insertGenres", author = "dev", runAlways = true)
    public void insertGenres(MongoTemplate mongoTemplate) {
        mongoTemplate.insert(
                List.of(genre1, genre2, genre3, genre4, genre5, genre6),
                Genre.class
        );
    }

    @ChangeSet(order = "004", id = "insertBooks", author = "dev", runAlways = true)
    public void insertBooks(MongoTemplate mongoTemplate) {
        mongoTemplate.insert(
                List.of(book1, book2, book3),
                Book.class
        );
    }

    @ChangeSet(order = "005", id = "insertComments", author = "dev", runAlways = true)
    public void insertComments(MongoTemplate mongoTemplate) {
        mongoTemplate.insert(
                List.of(comment1, comment2, comment3, comment4, comment5, comment6),
                Comment.class
        );
    }
}