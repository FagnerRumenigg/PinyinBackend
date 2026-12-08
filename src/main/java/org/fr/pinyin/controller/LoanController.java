package org.fr.pinyin.controller;

import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.fr.pinyin.dto.LoanRequest;
import org.fr.pinyin.dto.LoanResponse;
import org.fr.pinyin.service.LoanService;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class LoanController {

    private final LoanService service;

    public LoanController(LoanService service) {
        this.service = service;
    }

    @PostMapping(path = "/copies/{id}/loan", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<LoanResponse> lend(@PathVariable Integer id, @Valid @RequestBody LoanRequest request) {
        LoanResponse loan = service.lend(id, request);
        return ResponseEntity.created(URI.create("/copies/" + id + "/loan")).body(loan);
    }

    @GetMapping("/loans/recipients")
    public List<String> suggestRecipients(@RequestParam(defaultValue = "") String query) {
        return service.suggestRecipients(query);
    }
}
