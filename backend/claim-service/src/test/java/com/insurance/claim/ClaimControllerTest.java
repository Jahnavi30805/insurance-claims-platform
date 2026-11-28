
package com.insurance.claim;

import com.insurance.claim.controller.ClaimController;
import com.insurance.claim.entity.Claim;
import com.insurance.claim.service.ClaimService;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.http.MediaType;

import java.util.List;
import java.util.Optional;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ClaimController.class)
@org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc(addFilters = false)
class ClaimControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ClaimService claimService;

    @Test
    void testCreateClaim() throws Exception {

        Claim claim = new Claim(
                "CLM3001", "POL3001", "Test Claimant",
                50000.0, "Hospital expenses", "PENDING"
        );

        when(claimService.createClaim(any(Claim.class)))
                .thenReturn(claim);

        mockMvc.perform(post("/api/claims")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                        "claimNumber": "CLM3001",
                        "policyNumber": "POL3001",
                        "claimantName": "Test Claimant",
                        "claimAmount": 50000.0,
                        "description": "Hospital expenses",
                        "status": "PENDING"
                    }
                    """))
                .andExpect(status().isCreated());
    }

    @Test
    void testGetAllClaims() throws Exception {

        when(claimService.getAllClaims())
                .thenReturn(List.of());

        mockMvc.perform(get("/api/claims"))
                .andExpect(status().isOk());
    }

    @Test
    void testGetClaimByNumber() throws Exception {

        Claim claim = new Claim(
                "CLM3001", "POL3001", "Test Claimant",
                50000.0, "Hospital expenses", "PENDING"
        );

        when(claimService.getClaimByNumber("CLM3001"))
                .thenReturn(Optional.of(claim));

        mockMvc.perform(get("/api/claims/CLM3001"))
                .andExpect(status().isOk());
    }

    @Test
    void testGetClaimsByPolicy() throws Exception {

        when(claimService.getClaimByPolicyNumber("POL3001"))
                .thenReturn(List.of());

        mockMvc.perform(get("/api/claims/policy/POL3001"))
                .andExpect(status().isOk());
    }

    @Test
    void testValidatePolicy() throws Exception {

        when(claimService.validatePolicy("POL3001"))
                .thenReturn(true);

        mockMvc.perform(get("/api/claims/validate-policy/POL3001"))
                .andExpect(status().isOk())
                .andExpect(content().string("true"));
    }

    @Test
    void testProcessApproval() throws Exception {

        when(claimService.requestApproval("CLM3001", "POL3001"))
                .thenReturn("APPROVED: Policy validated and approval recorded");

        mockMvc.perform(post("/api/claims/process-approval")
                .param("claimNumber", "CLM3001")
                .param("policyNumber", "POL3001"))
                .andExpect(status().isOk())
                .andExpect(content().string(
                    "APPROVED: Policy validated and approval recorded"
                ));
    }
}
