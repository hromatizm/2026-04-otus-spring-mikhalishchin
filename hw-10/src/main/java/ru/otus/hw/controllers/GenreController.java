package ru.otus.hw.controllers;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.otus.hw.converters.GenreConverter;
import ru.otus.hw.dto.GenreDto;
import ru.otus.hw.services.GenreService;

import java.util.List;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class GenreController {

    private final GenreService genreService;

    private final GenreConverter genreConverter;

    @GetMapping("/genres")
    public ResponseEntity<List<GenreDto>> findAll() {
        var genres = genreService.findAll();
        var dtos = genreConverter.toDtoList(genres);

        return ResponseEntity.ok(dtos);
    }
}