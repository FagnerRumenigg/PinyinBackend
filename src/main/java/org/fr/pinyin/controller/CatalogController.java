package org.fr.pinyin.controller;

import org.fr.pinyin.dto.CatalogEditionResponse;
import org.fr.pinyin.service.CatalogService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/catalog")
public class CatalogController {

    private final CatalogService service;

    public CatalogController(CatalogService service) {
        this.service = service;
    }

    @GetMapping("/isbn/{isbn}")
    public CatalogEditionResponse findByIsbn(@PathVariable String isbn) {
        return service.findByIsbn(isbn);
    }
}
