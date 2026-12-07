package org.fr.pinyin.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.List;
import org.fr.pinyin.dto.ErrorResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import tools.jackson.databind.ObjectMapper;

/** Serves only the requests that carry the token of this session. */
@Component
public class ApiTokenFilter extends OncePerRequestFilter {

    private static final String SCHEME = "Bearer";

    private final byte[] expectedHeader;
    private final ObjectMapper objectMapper;

    public ApiTokenFilter(@Value("${pinyin.api-token}") String token, ObjectMapper objectMapper) {
        this.expectedHeader = bytes(SCHEME + " " + token);
        this.objectMapper = objectMapper;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        if (isAuthorized(request)) {
            chain.doFilter(request, response);
        } else {
            reject(response);
        }
    }

    private boolean isAuthorized(HttpServletRequest request) {
        String header = request.getHeader(HttpHeaders.AUTHORIZATION);
        // Constant-time comparison, so the response time does not reveal the token
        return header != null && MessageDigest.isEqual(expectedHeader, bytes(header));
    }

    private void reject(HttpServletResponse response) throws IOException {
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setHeader(HttpHeaders.WWW_AUTHENTICATE, SCHEME);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        ErrorResponse error = new ErrorResponse("Token ausente ou inválido.", List.of());
        response.getWriter().write(objectMapper.writeValueAsString(error));
    }

    private static byte[] bytes(String value) {
        return value.getBytes(StandardCharsets.UTF_8);
    }
}
