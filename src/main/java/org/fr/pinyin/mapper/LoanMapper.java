package org.fr.pinyin.mapper;

import org.fr.pinyin.domain.Loan;
import org.fr.pinyin.domain.SearchText;
import org.fr.pinyin.entity.CopyEntity;
import org.fr.pinyin.entity.LoanEntity;
import org.springframework.stereotype.Component;

@Component
public class LoanMapper {

    public LoanEntity toEntity(Loan loan, CopyEntity copy) {
        LoanEntity entity = new LoanEntity();
        entity.setId(loan.getId());
        entity.setCopy(copy);
        entity.setRecipient(loan.getRecipient());
        entity.setSearchRecipient(SearchText.normalize(loan.getRecipient()));
        entity.setLentOn(loan.getLentOn());
        entity.setDueOn(loan.getDueOn());
        entity.setNote(loan.getNote());
        entity.setClosedOn(loan.getClosedOn());
        entity.setOutcome(loan.getOutcome());
        entity.setReturnNote(loan.getReturnNote());
        return entity;
    }

    public Loan toDomain(LoanEntity entity) {
        return new Loan(
                entity.getId(),
                entity.getRecipient(),
                entity.getLentOn(),
                entity.getDueOn(),
                entity.getNote(),
                entity.getClosedOn(),
                entity.getOutcome(),
                entity.getReturnNote());
    }
}
