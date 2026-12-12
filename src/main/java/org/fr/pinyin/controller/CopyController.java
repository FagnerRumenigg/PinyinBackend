package org.fr.pinyin.controller;

import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.fr.pinyin.dto.CopyPageResponse;
import org.fr.pinyin.dto.CopyResponse;
import org.fr.pinyin.dto.CopySearchRequest;
import org.fr.pinyin.dto.CopySelectionRequest;
import org.fr.pinyin.dto.CopySelectionResponse;
import org.fr.pinyin.dto.CopyRequest;
import org.fr.pinyin.service.CopySelectionService;
import org.fr.pinyin.service.CopyService;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/copies")
public class CopyController {

    private final CopyService service;
    private final CopySelectionService selection;

    public CopyController(CopyService service, CopySelectionService selection) {
        this.service = service;
        this.selection = selection;
    }

    @GetMapping
    public CopyPageResponse search(@Valid CopySearchRequest request) {
        return service.search(request);
    }

    @GetMapping("/selection")
    public CopySelectionResponse summarizeSelection(CopySelectionRequest request) {
        return selection.summarize(request);
    }

    @GetMapping("/selection/ids")
    public List<Integer> identifySelection(CopySelectionRequest request) {
        return selection.identify(request);
    }

    @GetMapping("/{id}")
    public CopyResponse findById(@PathVariable Integer id) {
        return service.findById(id);
    }

    @PutMapping(path = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE)
    public CopyResponse update(@PathVariable Integer id, @Valid @RequestBody CopyRequest request) {
        return service.update(id, request);
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CopyResponse> register(@Valid @RequestBody CopyRequest request) {
        CopyResponse copy = service.register(request);
        return ResponseEntity.created(URI.create("/copies/" + copy.id())).body(copy);
    }
}
