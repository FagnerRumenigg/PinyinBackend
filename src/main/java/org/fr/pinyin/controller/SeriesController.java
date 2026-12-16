package org.fr.pinyin.controller;

import jakarta.validation.Valid;
import java.util.List;
import org.fr.pinyin.dto.SeriesRegistrationRequest;
import org.fr.pinyin.dto.SeriesRegistrationResponse;
import org.fr.pinyin.dto.SeriesResponse;
import org.fr.pinyin.dto.SeriesSearchRequest;
import org.fr.pinyin.service.SeriesService;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/series")
public class SeriesController {

    private final SeriesService service;

    public SeriesController(SeriesService service) {
        this.service = service;
    }

    @GetMapping
    public List<SeriesResponse> search(SeriesSearchRequest request) {
        return service.search(request);
    }

    @PostMapping(path = "/copies", consumes = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public SeriesRegistrationResponse register(@Valid @RequestBody SeriesRegistrationRequest request) {
        return service.register(request);
    }
}
