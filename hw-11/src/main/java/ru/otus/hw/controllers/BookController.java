package ru.otus.hw.controllers;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import ru.otus.hw.converters.BookConverter;
import ru.otus.hw.converters.CommentConverter;
import ru.otus.hw.dto.BookDto;
import ru.otus.hw.dto.BookRequestDto;
import ru.otus.hw.dto.BookWithCommentsDto;
import ru.otus.hw.exceptions.EntityNotFoundException;
import ru.otus.hw.services.BookService;
import ru.otus.hw.services.CommentService;

import java.util.HashSet;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class BookController {

    private final BookService bookService;

    private final BookConverter bookConverter;

    private final CommentService commentService;

    private final CommentConverter commentConverter;

    @PostMapping("/books")
    @ResponseStatus(HttpStatus.CREATED)
    public Mono<BookDto> create(@Valid @RequestBody BookRequestDto requestDto) {
        var genreIds = new HashSet<>(requestDto.genreIds());
        return bookService.insert(requestDto.title(), requestDto.authorId(), genreIds)
                .map(bookConverter::toDto);
    }

    @GetMapping("/books")
    public Flux<BookDto> findAll() {
        return bookService.findAll()
                .map(bookConverter::toDto);
    }

    @GetMapping("/books/{id}")
    public Mono<BookWithCommentsDto> find(@PathVariable long id) {
        return bookService.findById(id)
                .switchIfEmpty(Mono.error(() ->
                        new EntityNotFoundException("Book with id %d not found".formatted(id))))
                .flatMap(book -> commentService.findByBookId(book.id())
                        .map(commentConverter::toDto)
                        .collectList()
                        .map(commentDtos -> bookConverter.toDto(book, commentDtos)));
    }

    @PutMapping("/books/{id}")
    public Mono<BookDto> update(@PathVariable long id, @Valid @RequestBody BookRequestDto requestDto) {
        var genreIds = new HashSet<>(requestDto.genreIds());
        return bookService.update(id, requestDto.title(), requestDto.authorId(), genreIds)
                .map(bookConverter::toDto);
    }

    @DeleteMapping("/books/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public Mono<Void> delete(@PathVariable long id) {
        return bookService.deleteById(id);
    }
}