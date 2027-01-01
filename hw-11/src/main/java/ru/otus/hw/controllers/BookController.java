package ru.otus.hw.controllers;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.otus.hw.converters.BookConverter;
import ru.otus.hw.converters.CommentConverter;
import ru.otus.hw.dto.BookDto;
import ru.otus.hw.dto.BookRequestDto;
import ru.otus.hw.dto.BookWithCommentsDto;
import ru.otus.hw.exceptions.EntityNotFoundException;
import ru.otus.hw.services.BookService;
import ru.otus.hw.services.CommentService;

import java.util.HashSet;
import java.util.List;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class BookController {

    private final BookService bookService;

    private final BookConverter bookConverter;

    private final CommentService commentService;

    private final CommentConverter commentConverter;

    @PostMapping("/books")
    public ResponseEntity<BookDto> create(@Valid @RequestBody BookRequestDto requestDto) {
        var genreIds = new HashSet<>(requestDto.genreIds());
        var model = bookService.insert(requestDto.title(), requestDto.authorId(), genreIds);
        var dto = bookConverter.toDto(model);

        return ResponseEntity.status(HttpStatus.CREATED).body(dto);
    }

    @GetMapping("/books")
    public ResponseEntity<List<BookDto>> findAll() {
        var books = bookService.findAll();
        var dtos = bookConverter.toDtoList(books);

        return ResponseEntity.ok(dtos);
    }

    @GetMapping("/books/{id}")
    public ResponseEntity<BookWithCommentsDto> find(@PathVariable long id) {
        var book = bookService.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Book with id %d not found".formatted(id)));
        var comments = commentService.findByBookId(book.getId());
        var commentDtos = commentConverter.toDtoList(comments);
        var dto = bookConverter.toDto(book, commentDtos);

        return ResponseEntity.ok(dto);
    }

    @PutMapping("/books/{id}")
    public ResponseEntity<BookDto> update(@PathVariable long id, @Valid @RequestBody BookRequestDto requestDto) {
        var genreIds = new HashSet<>(requestDto.genreIds());
        var model = bookService.update(id, requestDto.title(), requestDto.authorId(), genreIds);
        var dto = bookConverter.toDto(model);

        return ResponseEntity.ok(dto);
    }

    @DeleteMapping("/books/{id}")
    public ResponseEntity<Void> delete(@PathVariable long id) {
        bookService.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}