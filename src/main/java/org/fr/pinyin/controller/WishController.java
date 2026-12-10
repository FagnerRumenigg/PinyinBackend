package org.fr.pinyin.controller;

import jakarta.validation.Valid;
import java.net.URI;
import org.fr.pinyin.dto.CopyRequest;
import org.fr.pinyin.dto.CopyResponse;
import org.fr.pinyin.dto.WishCountsResponse;
import org.fr.pinyin.dto.WishPageResponse;
import org.fr.pinyin.dto.WishRequest;
import org.fr.pinyin.dto.WishResponse;
import org.fr.pinyin.dto.WishSearchRequest;
import org.fr.pinyin.service.WishService;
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
@RequestMapping("/wishes")
public class WishController {

    private final WishService service;

    public WishController(WishService service) {
        this.service = service;
    }

    @GetMapping
    public WishPageResponse search(@Valid WishSearchRequest request) {
        return service.search(request);
    }

    @GetMapping("/counts")
    public WishCountsResponse counts() {
        return service.counts();
    }

    @GetMapping("/{id}")
    public WishResponse findById(@PathVariable Integer id) {
        return service.findById(id);
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<WishResponse> create(@Valid @RequestBody WishRequest request) {
        WishResponse wish = service.create(request);
        return ResponseEntity.created(URI.create("/wishes/" + wish.id())).body(wish);
    }

    @PutMapping(path = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE)
    public WishResponse update(@PathVariable Integer id, @Valid @RequestBody WishRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Integer id) {
        service.delete(id);
    }

    @PostMapping("/{id}/abandonment")
    public WishResponse abandon(@PathVariable Integer id) {
        return service.abandon(id);
    }

    @DeleteMapping("/{id}/abandonment")
    public WishResponse resume(@PathVariable Integer id) {
        return service.resume(id);
    }

    @PostMapping(path = "/{id}/acquisition", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CopyResponse> acquire(@PathVariable Integer id, @Valid @RequestBody CopyRequest request) {
        CopyResponse copy = service.acquire(id, request);
        return ResponseEntity.created(URI.create("/copies/" + copy.id())).body(copy);
    }
}
