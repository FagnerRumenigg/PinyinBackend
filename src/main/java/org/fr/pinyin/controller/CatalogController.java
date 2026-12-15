package org.fr.pinyin.controller;

import jakarta.validation.Valid;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import org.fr.pinyin.domain.CoverImage;
import org.fr.pinyin.dto.BookPhotoResponse;
import org.fr.pinyin.dto.BookReadingRequest;
import org.fr.pinyin.dto.CatalogEditionResponse;
import org.fr.pinyin.dto.CatalogSearchRequest;
import org.fr.pinyin.service.BookPhotoService;
import org.fr.pinyin.service.CatalogService;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/catalog")
public class CatalogController {

    private final CatalogService service;
    private final BookPhotoService photos;

    public CatalogController(CatalogService service, BookPhotoService photos) {
        this.service = service;
        this.photos = photos;
    }

    @GetMapping("/search")
    public List<CatalogEditionResponse> search(@Valid CatalogSearchRequest request) {
        return service.searchByTitle(request.title());
    }

    @GetMapping("/isbn/{isbn}")
    public CatalogEditionResponse findByIsbn(@PathVariable String isbn) {
        return service.findByIsbn(isbn);
    }

    @PostMapping(path = "/image", consumes = {MediaType.IMAGE_JPEG_VALUE, MediaType.IMAGE_PNG_VALUE, "image/webp"})
    public BookPhotoResponse readPhoto(InputStream body) throws IOException {
        // One byte past the limit is enough to know it was exceeded, whatever the size of what was sent
        return photos.read(body.readNBytes(CoverImage.MAXIMUM_BYTES + 1));
    }

    @PostMapping(path = "/reading", consumes = MediaType.APPLICATION_JSON_VALUE)
    public BookPhotoResponse lookUpReading(@Valid @RequestBody BookReadingRequest request) {
        return photos.lookUp(request);
    }
}
