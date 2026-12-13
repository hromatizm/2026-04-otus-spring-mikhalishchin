package ru.otus.hw.converters;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import ru.otus.hw.dto.CommentDto;
import ru.otus.hw.models.Comment;

@RequiredArgsConstructor
@Component
public class CommentConverter {

    private final BookConverter bookConverter;


    public CommentDto toDto(Comment comment) {
        if (comment == null) {
            return null;
        }

        var bookDto = bookConverter.toDto(comment.getBook());

        return new CommentDto(
                comment.getId(),
                comment.getText(),
                bookDto
        );
    }

    public Comment toModel(CommentDto dto) {
        if (dto == null) {
            return null;
        }

        var book = bookConverter.toModel(dto.book());

        return new Comment(
                dto.id(),
                dto.text(),
                book
        );
    }
}
