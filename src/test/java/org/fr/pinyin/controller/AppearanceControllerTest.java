package org.fr.pinyin.controller;

import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.empty;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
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
class AppearanceControllerTest extends IntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void startsWithTheStandardLook() throws Exception {
        mockMvc.perform(get("/appearance"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.look").value("lavender"))
                .andExpect(jsonPath("$.theme").value("system"))
                .andExpect(jsonPath("$.buttonStyle").value("text"))
                .andExpect(jsonPath("$.titleFont").value("source-serif-4"))
                .andExpect(jsonPath("$.bodyFont").value("source-serif-4"))
                .andExpect(jsonPath("$.stillAnimations", empty()))
                .andExpect(jsonPath("$.colors.light").isEmpty())
                .andExpect(jsonPath("$.colors.dark").isEmpty());
    }

    @Test
    void keepsWhatWasSaved() throws Exception {
        save(body("painted", "dark", "icons", "inter", "\"arrival\",\"opening\"",
                "{\"light\":{\"primary\":\"#a1b2c3\",\"masthead-text\":\"#FFFFFF\"},\"dark\":{\"text\":\"#010203\"}}"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/appearance"))
                .andExpect(jsonPath("$.look").value("painted"))
                .andExpect(jsonPath("$.theme").value("dark"))
                .andExpect(jsonPath("$.buttonStyle").value("icons"))
                .andExpect(jsonPath("$.titleFont").value("source-serif-4"))
                .andExpect(jsonPath("$.bodyFont").value("inter"))
                .andExpect(jsonPath("$.stillAnimations", contains("arrival", "opening")))
                .andExpect(jsonPath("$.colors.light.primary").value("#A1B2C3"))
                .andExpect(jsonPath("$.colors.light.masthead-text").value("#FFFFFF"))
                .andExpect(jsonPath("$.colors.dark.text").value("#010203"));
    }

    @Test
    void replacesTheLookSavedBeforeColorsIncluded() throws Exception {
        save(body("lavender", "light", "text", "inter", "\"screens\"", "{\"light\":{\"primary\":\"#111111\"}}"));

        save(body("lavender", "system", "text", "inter", "", "{\"dark\":{\"accent\":\"#222222\"}}"))
                .andExpect(jsonPath("$.stillAnimations", empty()));

        mockMvc.perform(get("/appearance"))
                .andExpect(jsonPath("$.theme").value("system"))
                .andExpect(jsonPath("$.stillAnimations", empty()))
                .andExpect(jsonPath("$.colors.light").isEmpty())
                .andExpect(jsonPath("$.colors.dark.accent").value("#222222"));
    }

    @Test
    void goesBackToTheStandardLookWhenAsked() throws Exception {
        save(body("painted", "dark", "icons", "inter", "\"screens\"", "{\"light\":{\"primary\":\"#111111\"}}"));

        mockMvc.perform(delete("/appearance"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.look").value("lavender"));

        mockMvc.perform(get("/appearance"))
                .andExpect(jsonPath("$.look").value("lavender"))
                .andExpect(jsonPath("$.theme").value("system"))
                .andExpect(jsonPath("$.colors.light").isEmpty());
    }

    @Test
    void refusesAThemeButtonStyleOrAnimationThatDoesNotExist() throws Exception {
        save(body("lavender", "sepia", "text", "inter", "", "{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fields[0].field").value("theme"));
        save(body("lavender", "dark", "gif", "inter", "", "{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fields[0].field").value("buttonStyle"));
        save(body("lavender", "dark", "text", "inter", "\"dancing\"", "{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fields[0].field").value("stillAnimations"));
    }

    @Test
    void refusesASchemeOrAColorNameThatDoesNotExist() throws Exception {
        save(body("lavender", "dark", "text", "inter", "", "{\"sepia\":{\"primary\":\"#111111\"}}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fields[0].field").value("colors"));
        save(body("lavender", "dark", "text", "inter", "", "{\"light\":{\"scrollbar\":\"#111111\"}}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fields[0].field").value("colors.light"));
    }

    @Test
    void refusesWhatIsNotAColorOrAnIdentifier() throws Exception {
        save(body("lavender", "dark", "text", "inter", "", "{\"light\":{\"primary\":\"azul\"}}"))
                .andExpect(status().isBadRequest());
        save(body("lavender", "dark", "text", "inter", "", "{\"light\":{\"primary\":\"#FFF\"}}"))
                .andExpect(status().isBadRequest());
        save(body("Madeira Clara", "dark", "text", "inter", "", "{}")).andExpect(status().isBadRequest());
        save(body("lavender", "dark", "text", "../../etc/passwd", "", "{}")).andExpect(status().isBadRequest());
    }

    @Test
    void refusesARequestWithoutTheWholeLook() throws Exception {
        mockMvc.perform(put("/appearance").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest());
    }

    private static String body(String look, String theme, String buttonStyle, String bodyFont, String animations,
            String colors) {
        return "{\"look\":\"" + look + "\",\"theme\":\"" + theme + "\",\"buttonStyle\":\"" + buttonStyle
                + "\",\"titleFont\":\"source-serif-4\",\"bodyFont\":\"" + bodyFont
                + "\",\"stillAnimations\":[" + animations + "],\"colors\":" + colors + "}";
    }

    private ResultActions save(String body) throws Exception {
        return mockMvc.perform(put("/appearance").contentType(MediaType.APPLICATION_JSON).content(body));
    }
}
