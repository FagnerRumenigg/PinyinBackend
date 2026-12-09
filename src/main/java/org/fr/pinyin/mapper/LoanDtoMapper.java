package org.fr.pinyin.mapper;

import java.time.Clock;
import java.time.LocalDate;
import org.fr.pinyin.domain.Loan;
import org.fr.pinyin.dto.LoanRequest;
import org.fr.pinyin.dto.LoanResponse;
import org.springframework.stereotype.Component;

@Component
public class LoanDtoMapper {

    private final Clock clock;

    public LoanDtoMapper(Clock clock) {
        this.clock = clock;
    }

    public Loan toDomain(LoanRequest request) {
        return new Loan(request.recipient(), request.lentOn(), request.dueOn(), request.note());
    }

    public LoanResponse toResponse(Loan loan) {
        return new LoanResponse(
                loan.getRecipient(),
                loan.getLentOn(),
                loan.getDueOn(),
                loan.getNote(),
                loan.statusOn(LocalDate.now(clock)),
                loan.getClosedOn(),
                loan.getOutcome(),
                loan.getReturnNote());
    }
}
