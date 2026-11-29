package com.insurance.claim;

import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import java.time.Instant;
import java.util.List;

import com.insurance.claim.config.RestTemplateConfig;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestTemplate;

class RestTemplateConfigTest {

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void forwardsTheOriginalBearerTokenToDownstreamServices() {
        String originalToken = JwtTestSupport.token("USER");
        Instant now = Instant.now();
        Jwt jwt = Jwt.withTokenValue(originalToken)
                .header("alg", "HS256")
                .subject("claims@example.test")
                .issuedAt(now)
                .expiresAt(now.plusSeconds(300))
                .claim("role", "USER")
                .build();
        SecurityContextHolder.getContext().setAuthentication(
                new JwtAuthenticationToken(
                        jwt, List.of(new SimpleGrantedAuthority("ROLE_USER"))));

        RestTemplate restTemplate = new RestTemplateConfig().restTemplate();
        MockRestServiceServer server = MockRestServiceServer.createServer(restTemplate);
        server.expect(requestTo("http://policy-service/api/policies/POL-1/validate"))
                .andExpect(header("Authorization", "Bearer " + originalToken))
                .andRespond(withSuccess("true", org.springframework.http.MediaType.APPLICATION_JSON));

        restTemplate.execute(
                "http://policy-service/api/policies/POL-1/validate",
                HttpMethod.GET,
                null,
                response -> null);

        server.verify();
    }
}
