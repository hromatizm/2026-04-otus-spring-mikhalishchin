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
        var bookDto = bookConverter.toDto(comment.getBook());

        return new CommentDto(
                comment.getId(),
                comment.getText(),
                bookDto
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
