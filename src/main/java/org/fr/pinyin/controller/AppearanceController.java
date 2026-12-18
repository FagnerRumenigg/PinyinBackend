package org.fr.pinyin.controller;

import jakarta.validation.Valid;
import org.fr.pinyin.dto.AppearanceRequest;
import org.fr.pinyin.dto.AppearanceResponse;
import org.fr.pinyin.mapper.AppearanceDtoMapper;
import org.fr.pinyin.service.AppearanceService;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/appearance")
public class AppearanceController {

    private final AppearanceService service;

    private final AppearanceDtoMapper mapper;

    public AppearanceController(AppearanceService service, AppearanceDtoMapper mapper) {
        this.service = service;
        this.mapper = mapper;
    }

    @GetMapping
    public AppearanceResponse find() {
        return mapper.toResponse(service.find());
    }

    @PutMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    public AppearanceResponse save(@Valid @RequestBody AppearanceRequest request) {
        return mapper.toResponse(service.save(mapper.toDomain(request)));
    }

    @DeleteMapping
    public AppearanceResponse restoreStandard() {
        return mapper.toResponse(service.restoreStandard());
    }
}
