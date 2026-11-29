package com.insurance.auth;

import static org.mockito.Mockito.when;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

import java.util.List;
import java.util.Optional;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

import com.insurance.auth.jwt.JwtFilter;
import com.insurance.auth.jwt.JwtUtil;
import com.insurance.auth.controller.AuthController;
import com.insurance.auth.entity.User;
import com.insurance.auth.service.AuthenticationService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;
import com.insurance.auth.config.SecurityConfig;

@WebMvcTest(AuthController.class)
@Import({SecurityConfig.class, JwtFilter.class, JwtUtil.class})
class AuthSecurityTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtUtil jwtUtil;

    @MockitoBean
    private AuthenticationService authenticationService;

    @DynamicPropertySource
    static void jwtProperties(DynamicPropertyRegistry registry) {
        JwtTestSupport.registerProperties(registry);
    }

    @Test
    void acceptsValidUserTokenAndRejectsUserFromAdminEndpoint() throws Exception {
        when(authenticationService.getAllUsers()).thenReturn(List.of());

        mockMvc.perform(get("/api/auth/protected")
                        .header("Authorization", "Bearer " + JwtTestSupport.token("USER")))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/auth/protected")
                        .header("Authorization", "Bearer " + JwtTestSupport.token("POLICYHOLDER")))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/auth/users")
                        .header("Authorization", "Bearer " + JwtTestSupport.token("USER")))
                .andExpect(status().isForbidden());
    }

    @Test
    void allowsAdminTokenOnAdminEndpoint() throws Exception {
        when(authenticationService.getAllUsers()).thenReturn(List.of());

        mockMvc.perform(get("/api/auth/users")
                        .header("Authorization", "Bearer " + JwtTestSupport.token("ADMIN")))
                .andExpect(status().isOk());
    }

    @Test
    void returnsTheAuthenticatedUsersSafeProfile() throws Exception {
        when(authenticationService.getUserByEmail("claims@example.test"))
                .thenReturn(Optional.of(new User(
                        "Claims User",
                        "claims@example.test",
                        "not-returned",
                        "POLICYHOLDER")));

        mockMvc.perform(get("/api/auth/me")
                        .header("Authorization", "Bearer " + JwtTestSupport.token("POLICYHOLDER")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Claims User"))
                .andExpect(jsonPath("$.email").value("claims@example.test"))
                .andExpect(jsonPath("$.role").value("POLICYHOLDER"))
                .andExpect(jsonPath("$.password").doesNotExist());
    }

    @Test
    void rejectsMissingInvalidAndExpiredTokens() throws Exception {
        mockMvc.perform(get("/api/auth/protected"))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(get("/api/auth/protected")
                        .header("Authorization", "Bearer invalid.token.value"))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(get("/api/auth/protected")
                        .header("Authorization", "Bearer " + JwtTestSupport.wrongAlgorithmToken("USER")))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(get("/api/auth/protected")
                        .header("Authorization", "Bearer " + JwtTestSupport.expiredToken("USER")))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void issuesHs256Tokens() {
        String token = jwtUtil.generateToken("claims@example.test", "USER");
        String header = new String(
                Base64.getUrlDecoder().decode(token.split("\\.")[0]),
                StandardCharsets.UTF_8);

        assertTrue(header.contains("\"alg\":\"HS256\""));
        assertTrue(jwtUtil.validateToken(token));
    }
}
