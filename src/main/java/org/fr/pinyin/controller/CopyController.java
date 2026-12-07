package org.fr.pinyin.controller;

import jakarta.validation.Valid;
import java.net.URI;
import org.fr.pinyin.dto.CopyPageResponse;
import org.fr.pinyin.dto.CopyResponse;
import org.fr.pinyin.dto.CopySearchRequest;
import org.fr.pinyin.dto.CreateCopyRequest;
import org.fr.pinyin.service.CopyService;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/copies")
public class CopyController {

    private final CopyService service;

    public CopyController(CopyService service) {
        this.service = service;
    }

    @GetMapping
    public CopyPageResponse search(@Valid CopySearchRequest request) {
        return service.search(request);
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CopyResponse> register(@Valid @RequestBody CreateCopyRequest request) {
        CopyResponse copy = service.register(request);
        return ResponseEntity.created(URI.create("/copies/" + copy.id())).body(copy);
    }
}
