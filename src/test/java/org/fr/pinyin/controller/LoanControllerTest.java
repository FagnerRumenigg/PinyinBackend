package org.fr.pinyin.controller;

import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.nullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import jakarta.persistence.EntityManager;
import java.time.LocalDate;
import java.util.List;
import org.fr.pinyin.IntegrationTest;
import org.fr.pinyin.dto.CopyRequest;
import org.fr.pinyin.service.CopyService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

@AutoConfigureMockMvc
@Transactional
class LoanControllerTest extends IntegrationTest {

    private static final int UNKNOWN_ID = 999_999;
    private static final LocalDate TODAY = LocalDate.now();

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private CopyService copies;

    @Autowired
    private EntityManager entityManager;

    private int hobbit;
    private int dune;

    @BeforeEach
    void registerCopies() {
        hobbit = register("O Hobbit");
        dune = register("Duna");
    }

    @Test
    void lendsTheCopyAndShowsWhoHasIt() throws Exception {
        lend(hobbit, "  Mariana  ", TODAY, TODAY.plusDays(7))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.recipient").value("Mariana"))
                .andExpect(jsonPath("$.status").value("ON_TIME"));

        mockMvc.perform(get("/copies/{id}", hobbit))
                .andExpect(jsonPath("$.loan.recipient").value("Mariana"))
                .andExpect(jsonPath("$.loan.closedOn", nullValue()));
        mockMvc.perform(get("/copies/{id}", dune)).andExpect(jsonPath("$.loan", nullValue()));
    }

    @Test
    void tellsTheSituationFromTheExpectedDate() throws Exception {
        lend(hobbit, "Ana", TODAY.minusDays(10), TODAY.minusDays(1))
                .andExpect(jsonPath("$.status").value("OVERDUE"));
        lend(dune, "Ana", TODAY, null).andExpect(jsonPath("$.status").value("NO_DUE_DATE"));
    }

    @Test
    void keepsOnlyOneOpenLoanForACopy() throws Exception {
        lend(hobbit, "Ana", TODAY, null);

        lend(hobbit, "Marcos", TODAY, null).andExpect(status().isConflict());
    }

    @Test
    void refusesWrongDataPointingTheField() throws Exception {
        lend(hobbit, " ", TODAY, null)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fields[*].field", contains("recipient")));
        lend(hobbit, "Ana", TODAY.plusDays(1), null)
                .andExpect(jsonPath("$.fields[*].field", contains("lentOn")));
        lend(hobbit, "Ana", TODAY, TODAY.minusDays(1))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fields[*].field", contains("dueOn")));
        lend(UNKNOWN_ID, "Ana", TODAY, null).andExpect(status().isNotFound());
    }

    @Test
    void doesNotLendACopyThatLeftTheCollection() throws Exception {
        remove(hobbit, TODAY, null);

        lend(hobbit, "Ana", TODAY, null).andExpect(status().isConflict());
    }

    @Test
    void asksWhatHappenedBeforeRemovingALentCopy() throws Exception {
        lend(hobbit, "Ana", TODAY.minusDays(3), null);

        remove(hobbit, TODAY, null)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fields[*].field", contains("loanOutcome")));
        remove(hobbit, TODAY.minusDays(4), "RETURNED")
                .andExpect(jsonPath("$.fields[*].field", contains("removedOn")));
        remove(hobbit, TODAY, "NOT_RETURNED").andExpect(status().isCreated());
        entityManager.flush();

        mockMvc.perform(get("/copies/{id}", hobbit)).andExpect(jsonPath("$.loan", nullValue()));
    }

    @Test
    void suggestsEachNameOnceTheLastUsedFirst() throws Exception {
        lend(hobbit, "mariana", TODAY, null);
        remove(hobbit, TODAY, "RETURNED");
        entityManager.flush();
        lend(dune, "Marcos", TODAY, null);
        int uzumaki = register("Uzumaki");
        lend(uzumaki, "Mariana", TODAY, null);

        mockMvc.perform(get("/loans/recipients").param("query", "MAR"))
                .andExpect(jsonPath("$", contains("Mariana", "Marcos")));
        mockMvc.perform(get("/loans/recipients").param("query", "%"))
                .andExpect(jsonPath("$", empty()));
    }

    @Test
    void registersTheReturnAndMovesTheLoanToTheHistory() throws Exception {
        lend(hobbit, "Ana", TODAY.minusDays(3), null);

        giveBack(hobbit, TODAY.minusDays(4))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fields[*].field", contains("returnedOn")));
        giveBack(hobbit, TODAY)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.outcome").value("RETURNED"))
                .andExpect(jsonPath("$.status", nullValue()));
        entityManager.flush();
        giveBack(hobbit, TODAY).andExpect(status().isConflict());

        mockMvc.perform(get("/loans")).andExpect(jsonPath("$.totalElements").value(0));
        mockMvc.perform(get("/loans/history"))
                .andExpect(jsonPath("$.items[*].copy.title", contains("O Hobbit")))
                .andExpect(jsonPath("$.items[0].loan.closedOn").value(TODAY.toString()));
        lend(hobbit, "Marcos", TODAY, null).andExpect(status().isCreated());
    }

    @Test
    void listsOpenLoansByExpectedDateAndFiltersThem() throws Exception {
        int uzumaki = register("Uzumaki");
        lend(uzumaki, "Ana", TODAY, null);
        lend(dune, "Marcos", TODAY, TODAY);
        lend(hobbit, "Mariana", TODAY.minusDays(9), TODAY.minusDays(1));

        mockMvc.perform(get("/loans"))
                .andExpect(jsonPath("$.items[*].copy.title", contains("O Hobbit", "Duna", "Uzumaki")))
                .andExpect(jsonPath("$.items[*].loan.status", contains("OVERDUE", "ON_TIME", "NO_DUE_DATE")));
        mockMvc.perform(get("/loans").param("status", "ON_TIME"))
                .andExpect(jsonPath("$.items[*].copy.title", contains("Duna")));
        mockMvc.perform(get("/loans").param("status", "OVERDUE"))
                .andExpect(jsonPath("$.items[*].copy.title", contains("O Hobbit")));
        mockMvc.perform(get("/loans").param("status", "NO_DUE_DATE"))
                .andExpect(jsonPath("$.items[*].copy.title", contains("Uzumaki")));
        mockMvc.perform(get("/loans").param("query", "mar"))
                .andExpect(jsonPath("$.totalElements").value(2));
        mockMvc.perform(get("/loans").param("query", "duna").param("size", "1"))
                .andExpect(jsonPath("$.totalPages").value(1));
        mockMvc.perform(get("/loans").param("status", "LATE")).andExpect(status().isBadRequest());
    }

    @Test
    void filtersTheHistoryByOutcome() throws Exception {
        lend(hobbit, "Ana", TODAY, null);
        giveBack(hobbit, TODAY);
        lend(dune, "Marcos", TODAY, null);
        remove(dune, TODAY, "NOT_RETURNED");
        entityManager.flush();

        mockMvc.perform(get("/loans/history"))
                .andExpect(jsonPath("$.items[*].copy.title", contains("Duna", "O Hobbit")));
        mockMvc.perform(get("/loans/history").param("outcome", "NOT_RETURNED"))
                .andExpect(jsonPath("$.items[*].copy.title", contains("Duna")));
        mockMvc.perform(get("/loans/history").param("query", "ana"))
                .andExpect(jsonPath("$.items[*].copy.title", contains("O Hobbit")));
    }

    private ResultActions giveBack(int id, LocalDate returnedOn) throws Exception {
        return send("/copies/" + id + "/loan/return", """
                {"returnedOn": "%s"}
                """.formatted(returnedOn));
    }

    private int register(String title) {
        return copies.register(new CopyRequest(
                title, null, List.of(), null, null, null, null, null, null, null, null, null, null, null, null)).id();
    }

    private ResultActions lend(int id, String recipient, LocalDate lentOn, LocalDate dueOn) throws Exception {
        String due = dueOn == null ? "null" : "\"" + dueOn + "\"";
        return send("/copies/" + id + "/loan", """
                {"recipient": "%s", "lentOn": "%s", "dueOn": %s}
                """.formatted(recipient, lentOn, due));
    }

    private ResultActions remove(int id, LocalDate removedOn, String loanOutcome) throws Exception {
        String outcome = loanOutcome == null ? "null" : "\"" + loanOutcome + "\"";
        return send("/copies/" + id + "/removal", """
                {"removedOn": "%s", "loanOutcome": %s}
                """.formatted(removedOn, outcome));
    }

    private ResultActions send(String path, String body) throws Exception {
        return mockMvc.perform(post(path).contentType(MediaType.APPLICATION_JSON).content(body));
    }
}
