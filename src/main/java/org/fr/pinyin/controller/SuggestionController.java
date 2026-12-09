package org.fr.pinyin.controller;

import jakarta.validation.Valid;
import java.util.List;
import org.fr.pinyin.dto.SuggestionSearchRequest;
import org.fr.pinyin.service.SuggestionService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/suggestions")
public class SuggestionController {

    private final SuggestionService service;

    public SuggestionController(SuggestionService service) {
        this.service = service;
    }

    @GetMapping
    public List<String> search(@Valid SuggestionSearchRequest request) {
        return service.search(request);
    }
}
