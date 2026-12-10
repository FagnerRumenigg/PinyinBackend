package org.fr.pinyin.controller;

import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.empty;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import org.fr.pinyin.IntegrationTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.transaction.annotation.Transactional;

@AutoConfigureMockMvc
@Transactional
class WishControllerTest extends IntegrationTest {

    private static final String DUNE = "{\"title\": \"Duna\", \"authors\": [\"Frank Herbert\"]}";

    @Autowired
    private MockMvc mockMvc;

    private Integer piranesi;

    @BeforeEach
    void wishForABook() throws Exception {
        piranesi = create("{\"title\": \"Piranesi\", \"authors\": [\"Susanna Clarke\"],"
                + " \"desiredEdition\": \"ANY\", \"link\": \"https://loja.example/piranesi\","
                + " \"note\": \"Quero conhecer a história.\"}");
    }

    @Test
    void savesAPendingWishWithOnlyATitle() throws Exception {
        send(post("/wishes"), "{\"title\": \" Gideon Falls \", \"note\": \" \"}")
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.title").value("Gideon Falls"))
                .andExpect(jsonPath("$.status").value("PENDING"))
                .andExpect(jsonPath("$.authors", empty()))
                .andExpect(jsonPath("$.desiredEdition").doesNotExist())
                .andExpect(jsonPath("$.note").doesNotExist())
                .andExpect(jsonPath("$.fallbackCoverColor").isString());
    }

    @Test
    void refusesAWishWithoutTitleOrWithALinkThatIsNotWeb() throws Exception {
        send(post("/wishes"), "{\"title\": \" \"}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fields[0].field").value("title"));
        send(post("/wishes"), "{\"title\": \"Duna\", \"link\": \"javascript:alert(1)\"}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fields[0].field").value("link"));
        send(post("/wishes"), "{\"title\": \"Duna\", \"desiredEdition\": \"SIGNED\"}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fields[0].field").value("desiredEdition"));
    }

    @Test
    void listsByStatusWithTheCountsOfEachTab() throws Exception {
        Integer gideon = create("{\"title\": \"Gideon Falls\"}");
        Integer dune = create(DUNE);
        mockMvc.perform(post("/wishes/" + dune + "/abandonment")).andExpect(status().isOk());

        mockMvc.perform(get("/wishes"))
                .andExpect(jsonPath("$.items[*].title", contains("Gideon Falls", "Piranesi")))
                .andExpect(jsonPath("$.totalElements").value(2));
        mockMvc.perform(get("/wishes").param("status", "ABANDONED"))
                .andExpect(jsonPath("$.items[*].title", contains("Duna")));
        mockMvc.perform(get("/wishes/counts"))
                .andExpect(jsonPath("$.pending").value(2))
                .andExpect(jsonPath("$.fulfilled").value(0))
                .andExpect(jsonPath("$.abandoned").value(1));
        mockMvc.perform(get("/wishes").param("sort", "TITLE"))
                .andExpect(jsonPath("$.items[*].title", contains("Gideon Falls", "Piranesi")));
        mockMvc.perform(get("/wishes").param("sort", "OLDEST"))
                .andExpect(jsonPath("$.items[0].id").value(piranesi));
        mockMvc.perform(get("/wishes").param("query", "GIDÉON"))
                .andExpect(jsonPath("$.items[*].id", contains(gideon)));
    }

    @Test
    void changesAPendingWishOnly() throws Exception {
        send(put("/wishes/" + piranesi), "{\"title\": \"Piranesi (capa dura)\", \"desiredEdition\": \"ILLUSTRATED\"}")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Piranesi (capa dura)"))
                .andExpect(jsonPath("$.link").doesNotExist());

        mockMvc.perform(post("/wishes/" + piranesi + "/abandonment"));
        send(put("/wishes/" + piranesi), DUNE).andExpect(status().isConflict());
    }

    @Test
    void givesUpOnAWishAndWishesItAgain() throws Exception {
        mockMvc.perform(post("/wishes/" + piranesi + "/abandonment"))
                .andExpect(jsonPath("$.status").value("ABANDONED"));
        mockMvc.perform(post("/wishes/" + piranesi + "/abandonment")).andExpect(status().isConflict());

        mockMvc.perform(delete("/wishes/" + piranesi + "/abandonment"))
                .andExpect(jsonPath("$.status").value("PENDING"));
        mockMvc.perform(delete("/wishes/" + piranesi + "/abandonment")).andExpect(status().isConflict());
    }

    @Test
    void deletesAWishThatWasNotAcquired() throws Exception {
        mockMvc.perform(delete("/wishes/" + piranesi)).andExpect(status().isNoContent());

        mockMvc.perform(get("/wishes/" + piranesi)).andExpect(status().isNotFound());
        mockMvc.perform(delete("/wishes/" + piranesi)).andExpect(status().isNotFound());
    }

    @Test
    void acquiringCreatesTheCopyAndFulfillsTheWish() throws Exception {
        String copy = send(post("/wishes/" + piranesi + "/acquisition"),
                "{\"title\": \"Piranesi\", \"authors\": [\"Susanna Clarke\"], \"publisher\": \"Intrínseca\"}")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title").value("Piranesi"))
                .andReturn().getResponse().getContentAsString();
        Integer copyId = JsonPath.read(copy, "$.id");

        mockMvc.perform(get("/wishes/" + piranesi))
                .andExpect(jsonPath("$.status").value("FULFILLED"))
                .andExpect(jsonPath("$.copyId").value(copyId));
        mockMvc.perform(get("/copies"))
                .andExpect(jsonPath("$.items[*].title", contains("Piranesi")));
        mockMvc.perform(get("/wishes").param("status", "FULFILLED"))
                .andExpect(jsonPath("$.items[*].id", contains(piranesi)));
    }

    @Test
    void sendingTheAcquisitionAgainDoesNotCreateAnotherCopy() throws Exception {
        String copy = "{\"title\": \"Piranesi\"}";
        send(post("/wishes/" + piranesi + "/acquisition"), copy).andExpect(status().isCreated());

        send(post("/wishes/" + piranesi + "/acquisition"), copy)
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Este desejo já foi realizado."));
        mockMvc.perform(get("/copies")).andExpect(jsonPath("$.totalElements").value(1));
        mockMvc.perform(delete("/wishes/" + piranesi)).andExpect(status().isConflict());
    }

    @Test
    void acquiresOnlyAPendingWishAndOnlyWithValidData() throws Exception {
        send(post("/wishes/" + piranesi + "/acquisition"), "{\"title\": \" \"}")
                .andExpect(status().isBadRequest());
        send(post("/wishes/999/acquisition"), "{\"title\": \"Duna\"}").andExpect(status().isNotFound());
        mockMvc.perform(post("/wishes/" + piranesi + "/abandonment"));
        send(post("/wishes/" + piranesi + "/acquisition"), "{\"title\": \"Piranesi\"}")
                .andExpect(status().isConflict());

        mockMvc.perform(get("/copies")).andExpect(jsonPath("$.items", empty()));
        mockMvc.perform(get("/wishes").param("status", "PENDING")).andExpect(jsonPath("$.items", empty()));
    }

    @Test
    void keepsWishesOutOfTheLibrary() throws Exception {
        mockMvc.perform(get("/copies").param("query", "piranesi"))
                .andExpect(jsonPath("$.items", empty()));
    }

    @Test
    void requiresTheToken() throws Exception {
        mockMvc.perform(get("/wishes").header(HttpHeaders.AUTHORIZATION, ""))
                .andExpect(status().isUnauthorized());
    }

    private Integer create(String body) throws Exception {
        String response = send(post("/wishes"), body).andReturn().getResponse().getContentAsString();
        return JsonPath.read(response, "$.id");
    }

    private ResultActions send(MockHttpServletRequestBuilder request, String body) throws Exception {
        return mockMvc.perform(request.contentType(MediaType.APPLICATION_JSON).content(body));
    }
}
