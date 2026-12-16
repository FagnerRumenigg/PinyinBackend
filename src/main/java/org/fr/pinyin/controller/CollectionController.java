package org.fr.pinyin.controller;

import jakarta.validation.Valid;
import java.net.URI;
import org.fr.pinyin.dto.CollectionCopiesRequest;
import org.fr.pinyin.dto.CollectionPageResponse;
import org.fr.pinyin.dto.CollectionPositionRequest;
import org.fr.pinyin.dto.CollectionRequest;
import org.fr.pinyin.dto.CollectionResponse;
import org.fr.pinyin.dto.CollectionSearchRequest;
import org.fr.pinyin.service.CollectionService;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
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
@RequestMapping("/collections")
public class CollectionController {

    private final CollectionService service;

    public CollectionController(CollectionService service) {
        this.service = service;
    }

    @GetMapping
    public CollectionPageResponse search(@Valid CollectionSearchRequest request) {
        return service.search(request);
    }

    @GetMapping("/{id}")
    public CollectionResponse findById(@PathVariable Integer id) {
        return service.findById(id);
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CollectionResponse> create(@Valid @RequestBody CollectionRequest request) {
        CollectionResponse collection = service.create(request);
        return ResponseEntity.created(URI.create("/collections/" + collection.id())).body(collection);
    }

    @PutMapping(path = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE)
    public CollectionResponse update(@PathVariable Integer id, @Valid @RequestBody CollectionRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Integer id) {
        service.delete(id);
    }

    @PutMapping(path = "/{id}/copies/{copyId}/position", consumes = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void move(@PathVariable Integer id, @PathVariable Integer copyId,
            @Valid @RequestBody CollectionPositionRequest request) {
        service.move(id, copyId, request.position());
    }

    @PostMapping(path = "/{id}/copies", consumes = MediaType.APPLICATION_JSON_VALUE)
    public CollectionResponse add(@PathVariable Integer id, @Valid @RequestBody CollectionCopiesRequest request) {
        return service.add(id, request);
    }

    @PostMapping(path = "/{id}/copies/removal", consumes = MediaType.APPLICATION_JSON_VALUE)
    public CollectionResponse takeOut(@PathVariable Integer id, @Valid @RequestBody CollectionCopiesRequest request) {
        return service.takeOut(id, request);
    }
}
