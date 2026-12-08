package org.fr.pinyin.controller;

import java.util.List;
import org.fr.pinyin.dto.SeriesResponse;
import org.fr.pinyin.dto.SeriesSearchRequest;
import org.fr.pinyin.service.SeriesService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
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
}
