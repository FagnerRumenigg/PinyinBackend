package org.fr.pinyin.controller;

import jakarta.validation.Valid;
import java.net.URI;
import org.fr.pinyin.dto.ShelfCopiesRequest;
import org.fr.pinyin.dto.ShelfDetailResponse;
import org.fr.pinyin.dto.ShelfLayoutRequest;
import org.fr.pinyin.dto.ShelfListRequest;
import org.fr.pinyin.dto.ShelfPageResponse;
import org.fr.pinyin.dto.ShelfRequest;
import org.fr.pinyin.dto.ShelfRowRequest;
import org.fr.pinyin.service.ShelfService;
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
@RequestMapping("/shelves")
public class ShelfController {

    private final ShelfService service;

    public ShelfController(ShelfService service) {
        this.service = service;
    }

    @GetMapping
    public ShelfPageResponse list(@Valid ShelfListRequest request) {
        return service.list(request);
    }

    @GetMapping("/{id}")
    public ShelfDetailResponse findById(@PathVariable Integer id) {
        return service.findById(id);
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<ShelfDetailResponse> create(@Valid @RequestBody ShelfRequest request) {
        ShelfDetailResponse shelf = service.create(request);
        return ResponseEntity.created(URI.create("/shelves/" + shelf.id())).body(shelf);
    }

    @PutMapping(path = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ShelfDetailResponse update(@PathVariable Integer id, @Valid @RequestBody ShelfRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Integer id) {
        service.delete(id);
    }

    @PostMapping("/{id}/rows")
    @ResponseStatus(HttpStatus.CREATED)
    public ShelfDetailResponse addRow(@PathVariable Integer id) {
        return service.addRow(id);
    }

    @PutMapping(path = "/{id}/rows/{rowId}", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ShelfDetailResponse renameRow(
            @PathVariable Integer id, @PathVariable Integer rowId, @Valid @RequestBody ShelfRowRequest request) {
        return service.renameRow(id, rowId, request);
    }

    @DeleteMapping("/{id}/rows/{rowId}")
    public ShelfDetailResponse removeRow(@PathVariable Integer id, @PathVariable Integer rowId) {
        return service.removeRow(id, rowId);
    }

    @PostMapping(path = "/{id}/rows/{rowId}/copies", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ShelfDetailResponse place(
            @PathVariable Integer id, @PathVariable Integer rowId, @Valid @RequestBody ShelfCopiesRequest request) {
        return service.place(id, rowId, request);
    }

    @PostMapping(path = "/{id}/copies/removal", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ShelfDetailResponse takeOut(@PathVariable Integer id, @Valid @RequestBody ShelfCopiesRequest request) {
        return service.takeOut(id, request);
    }

    @PutMapping(path = "/{id}/layout", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ShelfDetailResponse arrange(@PathVariable Integer id, @Valid @RequestBody ShelfLayoutRequest request) {
        return service.arrange(id, request);
    }

    @PostMapping("/{id}/organization")
    public ShelfDetailResponse organize(@PathVariable Integer id) {
        return service.organize(id);
    }
}
