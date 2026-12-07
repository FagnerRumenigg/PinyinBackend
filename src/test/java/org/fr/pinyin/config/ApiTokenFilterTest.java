package org.fr.pinyin.config;

import static org.assertj.core.api.Assertions.assertThat;

import jakarta.servlet.ServletException;
import java.io.IOException;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import tools.jackson.databind.json.JsonMapper;

class ApiTokenFilterTest {

    private static final String TOKEN = "token-used-only-by-this-test";

    private final ApiTokenFilter filter = new ApiTokenFilter(TOKEN, JsonMapper.builder().build());

    @Test
    void letsTheRightTokenThrough() throws ServletException, IOException {
        MockFilterChain chain = new MockFilterChain();

        MockHttpServletResponse response = send("Bearer " + TOKEN, chain);

        assertThat(response.getStatus()).isEqualTo(200);
        assertThat(chain.getRequest()).isNotNull();
    }

    @Test
    void stopsRequestsWithoutTheRightToken() throws ServletException, IOException {
        for (String header : new String[] {null, "", TOKEN, "Bearer outro", "Bearer " + TOKEN + "x"}) {
            MockFilterChain chain = new MockFilterChain();

            MockHttpServletResponse response = send(header, chain);

            assertThat(response.getStatus()).as("header %s", header).isEqualTo(401);
            assertThat(response.getContentAsString()).contains("Token ausente ou inválido.");
            assertThat(chain.getRequest()).isNull();
        }
    }

    private MockHttpServletResponse send(String header, MockFilterChain chain)
            throws ServletException, IOException {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/copies");
        if (header != null) {
            request.addHeader("Authorization", header);
        }
        MockHttpServletResponse response = new MockHttpServletResponse();
        filter.doFilter(request, response, chain);
        return response;
    }
}
