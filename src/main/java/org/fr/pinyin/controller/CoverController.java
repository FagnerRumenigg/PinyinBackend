package org.fr.pinyin.controller;

import java.io.IOException;
import java.io.InputStream;
import org.fr.pinyin.domain.CoverImage;
import org.fr.pinyin.service.CoverService;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/copies/{id}/cover")
public class CoverController {

    private final CoverService service;

    public CoverController(CoverService service) {
        this.service = service;
    }

    @GetMapping
    public ResponseEntity<byte[]> find(@PathVariable Integer id) {
        CoverImage cover = service.find(id);
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(cover.format().mediaType()))
                .body(cover.content());
    }

    @PutMapping(consumes = {MediaType.IMAGE_JPEG_VALUE, MediaType.IMAGE_PNG_VALUE, "image/webp"})
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void replace(@PathVariable Integer id, InputStream body) throws IOException {
        // One byte past the limit is enough to know it was exceeded, whatever the size of what was sent
        service.replace(id, body.readNBytes(CoverImage.MAXIMUM_BYTES + 1));
    }

    @DeleteMapping
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void remove(@PathVariable Integer id) {
        service.remove(id);
    }
}
