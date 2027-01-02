package ru.otus.hw.controllers;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;
import ru.otus.hw.converters.GenreConverter;
import ru.otus.hw.dto.GenreDto;
import ru.otus.hw.services.GenreService;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class GenreController {

    private final GenreService genreService;

    private final GenreConverter genreConverter;

    @GetMapping("/genres")
    public Flux<GenreDto> findAll() {
        return genreService.findAll()
                .map(genreConverter::toDto);
    }
}