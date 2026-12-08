package org.fr.pinyin.controller;

import jakarta.validation.Valid;
import java.net.URI;
import org.fr.pinyin.dto.RemovalRequest;
import org.fr.pinyin.dto.RemovalResponse;
import org.fr.pinyin.dto.RemovalSearchRequest;
import org.fr.pinyin.dto.RemovedCopyPageResponse;
import org.fr.pinyin.service.RemovalService;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class RemovalController {

    private final RemovalService service;

    public RemovalController(RemovalService service) {
        this.service = service;
    }

    @GetMapping("/removals")
    public RemovedCopyPageResponse search(@Valid RemovalSearchRequest request) {
        return service.search(request);
    }

    @PostMapping(path = "/copies/{id}/removal", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<RemovalResponse> remove(
            @PathVariable Integer id, @Valid @RequestBody RemovalRequest request) {
        RemovalResponse removal = service.remove(id, request);
        return ResponseEntity.created(URI.create("/copies/" + id + "/removal")).body(removal);
    }

    @DeleteMapping("/copies/{id}/removal")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void restore(@PathVariable Integer id) {
        service.restore(id);
    }
}
