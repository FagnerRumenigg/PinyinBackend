package org.fr.pinyin.repository;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.fr.pinyin.domain.LoanOutcome;
import org.fr.pinyin.entity.LoanEntity;
import org.springframework.data.domain.Limit;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/** An open loan is one that was not closed: the copy is with someone. */
public interface LoanRepository extends JpaRepository<LoanEntity, Integer> {

    Optional<LoanEntity> findByCopyIdAndClosedOnIsNull(Integer copyId);

    boolean existsByCopyIdAndClosedOnIsNull(Integer copyId);

    @Query("select loan from LoanEntity loan where loan.searchRecipient = :name order by loan.id")
    List<LoanEntity> findBySearchRecipient(@Param("name") String searchRecipient);

    /** The closest expected dates come first, and the loans without one come last. */
    @Query(value = """
            select loan from LoanEntity loan
            join fetch loan.copy copy
            join fetch copy.edition edition
            join fetch edition.work work
            where loan.closedOn is null
                and (work.searchTitle like :pattern escape '\\' or loan.searchRecipient like :pattern escape '\\')
                and (:status is null
                    or (:status = 'NO_DUE_DATE' and loan.dueOn is null)
                    or (:status = 'OVERDUE' and loan.dueOn < :today)
                    or (:status = 'ON_TIME' and loan.dueOn >= :today))
            order by case when loan.dueOn is null then 1 else 0 end, loan.dueOn, loan.lentOn, loan.id
            """,
            countQuery = """
            select count(loan) from LoanEntity loan
            where loan.closedOn is null
                and (loan.copy.edition.work.searchTitle like :pattern escape '\\'
                    or loan.searchRecipient like :pattern escape '\\')
                and (:status is null
                    or (:status = 'NO_DUE_DATE' and loan.dueOn is null)
                    or (:status = 'OVERDUE' and loan.dueOn < :today)
                    or (:status = 'ON_TIME' and loan.dueOn >= :today))
            """)
    Page<LoanEntity> searchOpen(@Param("pattern") String pattern, @Param("status") String status,
            @Param("today") LocalDate today, Pageable pageable);

    /** The last closed come first. */
    @Query(value = """
            select loan from LoanEntity loan
            join fetch loan.copy copy
            join fetch copy.edition edition
            join fetch edition.work work
            where loan.closedOn is not null
                and (work.searchTitle like :pattern escape '\\' or loan.searchRecipient like :pattern escape '\\')
                and (:outcome is null or loan.outcome = :outcome)
            order by loan.closedOn desc, loan.id desc
            """,
            countQuery = """
            select count(loan) from LoanEntity loan
            where loan.closedOn is not null
                and (loan.copy.edition.work.searchTitle like :pattern escape '\\'
                    or loan.searchRecipient like :pattern escape '\\')
                and (:outcome is null or loan.outcome = :outcome)
            """)
    Page<LoanEntity> searchClosed(
            @Param("pattern") String pattern, @Param("outcome") LoanOutcome outcome, Pageable pageable);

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

    /** Which of these copies are with someone. */
    @Query("""
            select loan.copy.id from LoanEntity loan
            where loan.closedOn is null and loan.copy.id in :copyIds
            """)
    Set<Integer> findLentAmong(@Param("copyIds") List<Integer> copyIds);

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("delete from LoanEntity loan where loan.copy.id in :copyIds")
    void deleteOfCopies(@Param("copyIds") Collection<Integer> copyIds);
}
