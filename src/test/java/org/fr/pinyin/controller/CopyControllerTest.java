package org.fr.pinyin.controller;

import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.matchesPattern;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.fr.pinyin.IntegrationTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

@AutoConfigureMockMvc
@Transactional
class CopyControllerTest extends IntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void registersACopyWithOnlyATitle() throws Exception {
        register("""
                {"title": "Duna", "publisher": "  "}
                """)
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", matchesPattern("/copies/\\d+")))
                .andExpect(jsonPath("$.title").value("Duna"))
                .andExpect(jsonPath("$.publisher").isEmpty())
                .andExpect(jsonPath("$.authors").isEmpty())
                .andExpect(jsonPath("$.fallbackCoverColor", matchesPattern("#[0-9A-F]{6}")))
                .andExpect(jsonPath("$.createdAt").isNotEmpty());
    }

    @Test
    void registersAllInformation() throws Exception {
        register("""
                {"title": "Uzumaki", "type": "MANGA", "authors": ["Junji Ito"], "publisher": "Devir",
                 "language": "Português", "format": "Capa dura", "isbn": "978-85-95084-74-2",
                 "series": "Uzumaki", "volume": 0, "acquiredOn": "2026-11-20", "notes": "Presente"}
                """)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.type").value("MANGA"))
                .andExpect(jsonPath("$.authors[0]").value("Junji Ito"))
                .andExpect(jsonPath("$.isbn").value("9788595084742"))
                .andExpect(jsonPath("$.volume").value(0))
                .andExpect(jsonPath("$.acquiredOn").value("2026-11-20"));
    }

    @Test
    void keepsTheStateThePlaceAndThePriceOfTheCopy() throws Exception {
        String created = register("""
                {"title": "Akira", "condition": "VERY_GOOD", "location": " Caixa no armário ", "price": 39.9}
                """)
                .andExpect(status().isCreated())
                .andReturn().getResponse().getHeader("Location");

        mockMvc.perform(get(created))
                .andExpect(jsonPath("$.condition").value("VERY_GOOD"))
                .andExpect(jsonPath("$.location").value("Caixa no armário"))
                .andExpect(jsonPath("$.price").value(39.9));

        mockMvc.perform(put(created).contentType(MediaType.APPLICATION_JSON).content("{\"title\": \"Akira\"}"))
                .andExpect(jsonPath("$.condition").isEmpty())
                .andExpect(jsonPath("$.location").isEmpty())
                .andExpect(jsonPath("$.price").isEmpty());
    }

    @Test
    void refusesAPriceThatIsNegativeOrHasMoreThanCents() throws Exception {
        register("""
                {"title": "Duna", "price": -1}
                """)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fields[0].field").value("price"));
        register("""
                {"title": "Duna", "price": 1.999}
                """)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fields[0].field").value("price"));
    }

    @Test
    void reportsEveryInvalidField() throws Exception {
        register("""
                {"title": " ", "isbn": "123", "volume": -1, "acquiredOn": "2999-01-01", "authors": [""]}
                """)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fields[*].field",
                        containsInAnyOrder("title", "isbn", "volume", "acquiredOn", "authors[0]")));
    }

    @Test
    void pointsToTheFieldThatCannotBeRead() throws Exception {
        assertUnreadableField("""
                {"title": "Duna", "type": "REVISTA"}
                """, "type", "Use um destes valores: BOOK, COMIC, MANGA.");
        assertUnreadableField("""
                {"title": "Duna", "acquiredOn": "20/11/2026"}
                """, "acquiredOn", "Use uma data válida no formato AAAA-MM-DD.");
        assertUnreadableField("""
                {"title": "Duna", "volume": "um"}
                """, "volume", "Use um número inteiro.");
    }

    @Test
    void rejectsMalformedJson() throws Exception {
        register("""
                {"title": "Duna",}
                """)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Não foi possível ler o corpo da requisição."));
    }

    @Test
    void refusesAWrongToken() throws Exception {
        mockMvc.perform(post("/copies")
                        .header("Authorization", "Bearer wrong")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isUnauthorized());
    }

    private void assertUnreadableField(String body, String field, String message) throws Exception {
        register(body)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fields[0].field").value(field))
                .andExpect(jsonPath("$.fields[0].message").value(message));
    }

    private ResultActions register(String body) throws Exception {
        return mockMvc.perform(post("/copies").contentType(MediaType.APPLICATION_JSON).content(body));
    }
}
