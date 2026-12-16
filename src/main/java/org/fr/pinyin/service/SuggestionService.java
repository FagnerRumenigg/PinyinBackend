package org.fr.pinyin.service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.fr.pinyin.domain.SearchText;
import org.fr.pinyin.domain.SuggestionField;
import org.fr.pinyin.dto.SuggestionSearchRequest;
import org.fr.pinyin.repository.SuggestionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SuggestionService {

    private static final int MAXIMUM_RESULTS = 20;

    private final SuggestionRepository repository;

    public SuggestionService(SuggestionRepository repository) {
        this.repository = repository;
    }

    /** Each value once, ignoring case and accents, as it was last written. */
    @Transactional(readOnly = true)
    public List<String> search(SuggestionSearchRequest request) {
        String part = SearchText.normalize(request.query());
        Map<String, String> found = new LinkedHashMap<>();
        for (String value : savedValues(request.field())) {
            String comparable = SearchText.normalize(value);
            if (comparable.contains(part)) {
                found.putIfAbsent(comparable, value);
            }
        }
        return found.values().stream().limit(MAXIMUM_RESULTS).toList();
    }

    private List<String> savedValues(SuggestionField field) {
        return switch (field) {
            case PUBLISHER -> repository.findPublishers();
            case LANGUAGE -> repository.findLanguages();
            case FORMAT -> repository.findFormats();
            case AUTHOR -> repository.findAuthors();
            case LOCATION -> repository.findLocations();
        };
    }
}
