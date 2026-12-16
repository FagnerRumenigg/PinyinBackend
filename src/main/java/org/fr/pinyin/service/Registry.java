package org.fr.pinyin.service;

import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.function.Function;
import org.fr.pinyin.domain.SearchText;
import org.fr.pinyin.dto.RegistryPageResponse;
import org.fr.pinyin.dto.RegistrySearchRequest;
import org.fr.pinyin.exception.RegistryConflictException;

/**
 * What series, authors and people have in common: they are names, known only as written on books
 * and loans, and the same one whatever its case and accents.
 */
final class Registry {

    private Registry() {
    }

    /** The entries whose name matches, in alphabetical order, a page of them. */
    static <T> RegistryPageResponse<T> page(
            Collection<T> entries, Function<T, String> name, RegistrySearchRequest request) {
        String part = SearchText.normalize(request.query());
        Function<T, String> comparable = entry -> SearchText.normalize(name.apply(entry));
        List<T> found = entries.stream()
                .filter(entry -> comparable.apply(entry).contains(part))
                .sorted(Comparator.comparing(comparable))
                .toList();
        List<T> items = found.stream()
                .skip((long) request.page() * request.size())
                .limit(request.size())
                .toList();
        int totalPages = Math.ceilDiv(found.size(), request.size());
        return new RegistryPageResponse<>(items, request.page(), request.size(), found.size(), totalPages);
    }

    static boolean isSameName(String first, String second) {
        return SearchText.normalize(first).equals(SearchText.normalize(second));
    }

    /** Taking the name of another entry joins the two, which only happens when confirmed. */
    static void requireConfirmedMerge(String current, String target, boolean isTaken, boolean isConfirmed) {
        if (isTaken && !isConfirmed && !isSameName(current, target)) {
            throw RegistryConflictException.nameTaken(target);
        }
    }
}
