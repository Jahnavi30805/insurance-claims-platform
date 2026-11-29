
package com.insurance.policy;

import com.insurance.policy.controller.PolicyController;
import com.insurance.policy.entity.Policy;
import com.insurance.policy.service.PolicyService;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.http.MediaType;

import java.util.List;
import java.util.Optional;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(PolicyController.class)
@AutoConfigureMockMvc(addFilters = false)
class PolicyControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private PolicyService policyService;

    @Test
    void testCreatePolicy() throws Exception {

        Policy policy = new Policy(
                "POL3001", "Test Holder",
                "HEALTH", 500000.0, "ACTIVE"
        );

        when(policyService.createPolicy(any(Policy.class)))
                .thenReturn(policy);

        mockMvc.perform(post("/api/policies")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                        "policyNumber": "POL3001",
                        "policyHolderName": "Test Holder",
                        "policyType": "HEALTH",
                        "coverageAmount": 500000.0,
                        "status": "ACTIVE"
                    }
                    """))
                .andExpect(status().isCreated());
    }

    @Test
    void testGetAllPolicies() throws Exception {

        when(policyService.getAllPolicies())
                .thenReturn(List.of());

        mockMvc.perform(get("/api/policies"))
                .andExpect(status().isOk());
    }

    @Test
    void testGetPolicyByNumber() throws Exception {

        Policy policy = new Policy(
                "POL3001", "Test Holder",
                "HEALTH", 500000.0, "ACTIVE"
        );

        when(policyService.getPolicyByNumber("POL3001"))
                .thenReturn(Optional.of(policy));

        mockMvc.perform(get("/api/policies/POL3001"))
                .andExpect(status().isOk());
    }

    @Test
    void testValidatePolicy() throws Exception {

        when(policyService.isPolicyValid("POL3001"))
                .thenReturn(true);

        mockMvc.perform(get("/api/policies/POL3001/validate"))
                .andExpect(status().isOk())
                .andExpect(content().string("true"));
    }
}
