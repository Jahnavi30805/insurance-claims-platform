package approval_service;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import com.insurance.approval.controller.ApprovalController;
import com.insurance.approval.config.SecurityConfig;
import com.insurance.approval.service.ApprovalService;
import com.insurance.approval.ApprovalServiceApplication;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ContextConfiguration;

@WebMvcTest(ApprovalController.class)
@Import(SecurityConfig.class)
@ContextConfiguration(classes = ApprovalServiceApplication.class)
class ApprovalSecurityTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ApprovalService approvalService;

    @DynamicPropertySource
    static void jwtProperties(DynamicPropertyRegistry registry) {
        JwtTestSupport.registerProperties(registry);
    }

    @Test
    void acceptsValidUserAndAdminTokens() throws Exception {
        when(approvalService.getAllApprovals()).thenReturn(List.of());

        mockMvc.perform(get("/api/approvals")
                        .header("Authorization", "Bearer " + JwtTestSupport.token("USER")))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/approvals")
                        .header("Authorization", "Bearer " + JwtTestSupport.token("POLICYHOLDER")))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/approvals")
                        .header("Authorization", "Bearer " + JwtTestSupport.token("ADMIN")))
                .andExpect(status().isOk());
    }

    @Test
    void rejectsMissingInvalidAndExpiredTokens() throws Exception {
        mockMvc.perform(get("/api/approvals"))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(get("/api/approvals")
                        .header("Authorization", "Bearer invalid.token.value"))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(get("/api/approvals")
                        .header("Authorization", "Bearer " + JwtTestSupport.wrongAlgorithmToken("USER")))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(get("/api/approvals")
                        .header("Authorization", "Bearer " + JwtTestSupport.expiredToken("USER")))
                .andExpect(status().isUnauthorized());
    }
}
