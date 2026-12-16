package org.fr.pinyin.repository;

import java.util.List;
import org.fr.pinyin.entity.CopyEntity;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;

/**
 * Every value saved in a field, the one of the last copy registered first. Copies that left the
 * collection count too: what was typed once can be typed again.
 */
public interface SuggestionRepository extends Repository<CopyEntity, Integer> {

    @Query("""
            select copy.edition.publisher from CopyEntity copy
            where copy.edition.publisher is not null
            order by copy.id desc
            """)
    List<String> findPublishers();

    @Query("""
            select copy.edition.language from CopyEntity copy
            where copy.edition.language is not null
            order by copy.id desc
            """)
    List<String> findLanguages();

    @Query("""
            select copy.edition.format from CopyEntity copy
            where copy.edition.format is not null
            order by copy.id desc
            """)
    List<String> findFormats();

    @Query("""
            select copy.location from CopyEntity copy
            where copy.location is not null
            order by copy.id desc
            """)
    List<String> findLocations();

    @Query("""
            select author from CopyEntity copy
            join copy.edition.work.authors author
            order by copy.id desc
            """)
    List<String> findAuthors();
}
