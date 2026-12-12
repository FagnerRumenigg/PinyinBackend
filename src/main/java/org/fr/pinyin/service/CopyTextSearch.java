package org.fr.pinyin.service;

import java.util.List;
import org.fr.pinyin.domain.Isbn;
import org.fr.pinyin.domain.SearchText;
import org.fr.pinyin.repository.AuthorCredit;
import org.fr.pinyin.repository.CopyRepository;
import org.springframework.stereotype.Component;

/** Turns what was typed into what the queries of copies compare with. */
@Component
public class CopyTextSearch {

    private final CopyRepository repository;

    public CopyTextSearch(CopyRepository repository) {
        this.repository = repository;
    }

    public TextMatch match(String query, boolean searchAuthors) {
        String isbn = Isbn.isValid(query) ? new Isbn(query).value() : null;
        String part = SearchText.normalize(query);
        return new TextMatch(
                LikePattern.containing(part),
                isbn,
                searchAuthors ? worksByAuthorsMatching(part) : List.of());
    }

    /** Author names are compared here, because the database cannot ignore their accents. */
    private List<Integer> worksByAuthorsMatching(String part) {
        return repository.findAuthorCredits().stream()
                .filter(credit -> SearchText.normalize(credit.author()).contains(part))
                .map(AuthorCredit::workId)
                .distinct()
                .toList();
    }
}
