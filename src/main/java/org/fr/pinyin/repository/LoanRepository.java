package org.fr.pinyin.repository;

import java.util.List;
import java.util.Optional;
import org.fr.pinyin.entity.LoanEntity;
import org.springframework.data.domain.Limit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/** An open loan is one that was not closed: the copy is with someone. */
public interface LoanRepository extends JpaRepository<LoanEntity, Integer> {

    Optional<LoanEntity> findByCopyIdAndClosedOnIsNull(Integer copyId);

    boolean existsByCopyIdAndClosedOnIsNull(Integer copyId);

    /** Each name once, as it was last written, the last used first. */
    @Query("""
            select loan.recipient from LoanEntity loan
            where loan.id in (
                select max(other.id) from LoanEntity other
                where other.searchRecipient like :namePattern escape '\\'
                group by other.searchRecipient)
            order by loan.id desc
            """)
    List<String> findRecipients(@Param("namePattern") String namePattern, Limit limit);
}
