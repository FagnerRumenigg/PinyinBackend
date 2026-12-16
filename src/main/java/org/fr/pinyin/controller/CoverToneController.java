package org.fr.pinyin.controller;

import jakarta.validation.Valid;
import org.fr.pinyin.dto.CoverTonesRequest;
import org.fr.pinyin.dto.CoverTonesResponse;
import org.fr.pinyin.dto.CustomToneListRequest;
import org.fr.pinyin.dto.CustomTonePageResponse;
import org.fr.pinyin.dto.CustomToneRequest;
import org.fr.pinyin.dto.CustomToneResponse;
import org.fr.pinyin.service.CoverToneService;
import org.fr.pinyin.service.CustomToneService;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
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

    private final CustomToneService customTones;

    public CoverToneController(CoverToneService service, CustomToneService customTones) {
        this.service = service;
        this.customTones = customTones;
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

    @GetMapping("/saved")
    public CustomTonePageResponse findSaved(@Valid CustomToneListRequest request) {
        return customTones.find(request);
    }

    @PostMapping(path = "/saved", consumes = MediaType.APPLICATION_JSON_VALUE)
    public CustomToneResponse save(@Valid @RequestBody CustomToneRequest request) {
        return customTones.save(request);
    }

    @DeleteMapping("/saved/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteSaved(@PathVariable Integer id) {
        customTones.delete(id);
    }
}
