package ru.otus.hw.controllers;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.otus.hw.converters.AuthorConverter;
import ru.otus.hw.dto.AuthorDto;
import ru.otus.hw.services.AuthorService;

import java.util.List;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class AuthorController {

    private final AuthorService authorService;

    private final AuthorConverter authorConverter;

    @GetMapping("/authors")
    public ResponseEntity<List<AuthorDto>> findAll() {
        var authors = authorService.findAll();
        var dtos = authorConverter.toDtoList(authors);

        return ResponseEntity.ok(dtos);
    }
}