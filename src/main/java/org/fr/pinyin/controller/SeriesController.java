package org.fr.pinyin.controller;

import jakarta.validation.Valid;
import java.util.List;
import org.fr.pinyin.domain.SeriesKey;
import org.fr.pinyin.dto.RegistryPageResponse;
import org.fr.pinyin.dto.RegistrySearchRequest;
import org.fr.pinyin.dto.SeriesRegistrationRequest;
import org.fr.pinyin.dto.SeriesRegistrationResponse;
import org.fr.pinyin.dto.SeriesResponse;
import org.fr.pinyin.dto.SeriesSearchRequest;
import org.fr.pinyin.dto.SeriesSummaryResponse;
import org.fr.pinyin.dto.SeriesUpdateRequest;
import org.fr.pinyin.service.SeriesRegistryService;
import org.fr.pinyin.service.SeriesService;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/series")
public class SeriesController {

    private final SeriesService service;
    private final SeriesRegistryService registry;

    public SeriesController(SeriesService service, SeriesRegistryService registry) {
        this.service = service;
        this.registry = registry;
    }

    @GetMapping("/registry")
    public RegistryPageResponse<SeriesSummaryResponse> list(@Valid RegistrySearchRequest request) {
        return registry.list(request);
    }

    /** The series and its edition go in parameters, as their names may have any character. */
    @PutMapping(path = "/registry", consumes = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void update(@RequestParam String name, @RequestParam(required = false) String editionName,
            @Valid @RequestBody SeriesUpdateRequest request) {
        registry.update(new SeriesKey(name, editionName), request);
    }

    @DeleteMapping("/registry")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@RequestParam String name, @RequestParam(required = false) String editionName) {
        registry.delete(new SeriesKey(name, editionName));
    }

    @GetMapping
    public List<SeriesResponse> search(SeriesSearchRequest request) {
        return service.search(request);
    }

    @PostMapping(path = "/copies", consumes = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public SeriesRegistrationResponse register(@Valid @RequestBody SeriesRegistrationRequest request) {
        return service.register(request);
    }
}
