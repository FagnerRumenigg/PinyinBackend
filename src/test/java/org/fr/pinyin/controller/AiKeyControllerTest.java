package org.fr.pinyin.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.fr.pinyin.IntegrationTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

@AutoConfigureMockMvc
@Transactional
class AiKeyControllerTest extends IntegrationTest {

    private static final String SECRET = "chave-usada-so-nos-testes";

    @Autowired
    private MockMvc mockMvc;

    @Test
    void startsWithoutAKey() throws Exception {
        mockMvc.perform(get("/settings/ai-key"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.configured").value(false));
    }

    @Test
    void savesTheKeyWithoutEverReturningIt() throws Exception {
        mockMvc.perform(put("/settings/ai-key").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"apiKey\": \"  " + SECRET + " \"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.configured").value(true))
                .andExpect(content().string(org.hamcrest.Matchers.not(org.hamcrest.Matchers.containsString(SECRET))));

        mockMvc.perform(get("/settings/ai-key"))
                .andExpect(jsonPath("$.configured").value(true))
                .andExpect(content().string(org.hamcrest.Matchers.not(org.hamcrest.Matchers.containsString(SECRET))));
    }

    @Test
    void replacesTheKey() throws Exception {
        save("primeira");
        save("segunda");

        mockMvc.perform(get("/settings/ai-key")).andExpect(jsonPath("$.configured").value(true));
    }

    @Test
    void removesTheKey() throws Exception {
        save(SECRET);

        mockMvc.perform(delete("/settings/ai-key")).andExpect(status().isNoContent());

        mockMvc.perform(get("/settings/ai-key")).andExpect(jsonPath("$.configured").value(false));
    }

    @Test
    void refusesABlankKey() throws Exception {
        mockMvc.perform(put("/settings/ai-key").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"apiKey\": \"   \"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fields[0].field").value("apiKey"));
    }

    private void save(String key) throws Exception {
        mockMvc.perform(put("/settings/ai-key").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"apiKey\": \"" + key + "\"}"))
                .andExpect(status().isOk());
    }
}
