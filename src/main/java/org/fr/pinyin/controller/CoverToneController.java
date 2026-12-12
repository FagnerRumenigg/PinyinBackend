package org.fr.pinyin.controller;

import jakarta.validation.Valid;
import org.fr.pinyin.dto.CoverTonesRequest;
import org.fr.pinyin.dto.CoverTonesResponse;
import org.fr.pinyin.service.CoverToneService;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/cover-tones")
public class CoverToneController {

    private final CoverToneService service;

    public CoverToneController(CoverToneService service) {
        this.service = service;
    }

    @GetMapping
    public CoverTonesResponse find() {
        return service.find();
    }

    @PutMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    public CoverTonesResponse choose(@Valid @RequestBody CoverTonesRequest request) {
        return service.choose(request);
    }

    @PostMapping("/application")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void apply() {
        service.apply();
    }
}
