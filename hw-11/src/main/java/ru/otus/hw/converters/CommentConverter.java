package ru.otus.hw.converters;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import ru.otus.hw.dto.CommentDto;
import ru.otus.hw.models.Comment;

import java.util.List;

import static java.util.Collections.emptyList;

@RequiredArgsConstructor
@Component
public class CommentConverter {

    private final BookConverter bookConverter;


    public CommentDto toDto(Comment comment) {
        if (comment == null) {
            return null;
        }
        return new CommentDto(
                comment.id(),
                comment.text(),
                comment.bookId()
        );
    }

    public List<CommentDto> toDtoList(List<Comment> comments) {
        if (comments == null) {
            return emptyList();
        }
        return comments.stream()
                .map(this::toDto)
                .toList();
    }
}
