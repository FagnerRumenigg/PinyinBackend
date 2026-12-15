package org.fr.pinyin.controller;

import jakarta.validation.Valid;
import org.fr.pinyin.dto.AiKeyRequest;
import org.fr.pinyin.dto.AiKeyResponse;
import org.fr.pinyin.service.AiKeyService;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/settings/ai-key")
public class AiKeyController {

    private final AiKeyService service;

    public AiKeyController(AiKeyService service) {
        this.service = service;
    }

    @GetMapping
    public AiKeyResponse find() {
        return service.find();
    }

    @PutMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    public AiKeyResponse save(@Valid @RequestBody AiKeyRequest request) {
        return service.save(request);
    }

    @DeleteMapping
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void remove() {
        service.remove();
    }
}
