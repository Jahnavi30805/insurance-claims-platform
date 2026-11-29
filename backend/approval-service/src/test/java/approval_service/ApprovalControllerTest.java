
package approval_service;

import com.insurance.approval.controller.ApprovalController;
import com.insurance.approval.entity.Approval;
import com.insurance.approval.service.ApprovalService;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Optional;
import com.insurance.approval.ApprovalServiceApplication;
import org.springframework.test.context.ContextConfiguration;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ApprovalController.class)
@AutoConfigureMockMvc(addFilters = false)
@ContextConfiguration(classes = ApprovalServiceApplication.class)
class ApprovalControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ApprovalService approvalService;

    private Approval createSampleApproval() {
        Approval approval = new Approval();
        approval.setClaimNumber("CLM1001");
        approval.setPolicyNumber("POL1001");
        approval.setDecision("APPROVED");
        approval.setRemarks("Policy validation successful");
        return approval;
    }

    @Test
    void testHealth() throws Exception {
        mockMvc.perform(get("/api/approvals/health"))
                .andExpect(status().isOk())
                .andExpect(content().string("Approval Service is running"));
    }

    @Test
    void testCreateApproval() throws Exception {
        when(approvalService.createApproval(any(Approval.class)))
                .thenReturn(createSampleApproval());

        mockMvc.perform(post("/api/approvals")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                        "claimNumber": "CLM1001",
                        "policyNumber": "POL1001",
                        "decision": "APPROVED",
                        "remarks": "Policy validation successful"
                    }
                    """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.claimNumber").value("CLM1001"));
    }

    @Test
    void testGetAllApprovals() throws Exception {
        when(approvalService.getAllApprovals())
                .thenReturn(List.of(createSampleApproval()));

        mockMvc.perform(get("/api/approvals"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].claimNumber").value("CLM1001"));
    }

    @Test
    void testGetApprovalByClaimNumber() throws Exception {
        when(approvalService.getApprovalByClaimNumber("CLM1001"))
                .thenReturn(Optional.of(createSampleApproval()));

        mockMvc.perform(get("/api/approvals/claim/CLM1001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.claimNumber").value("CLM1001"));
    }

    @Test
    void testGetApprovalNotFound() throws Exception {
        when(approvalService.getApprovalByClaimNumber("CLM9999"))
                .thenReturn(Optional.empty());

        mockMvc.perform(get("/api/approvals/claim/CLM9999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void testGetApprovalsByPolicy() throws Exception {
        when(approvalService.getApprovalByPolicyNumber("POL1001"))
                .thenReturn(List.of(createSampleApproval()));

        mockMvc.perform(get("/api/approvals/policy/POL1001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].policyNumber").value("POL1001"));
    }

    @Test
    void testUpdateApproval() throws Exception {
        when(approvalService.updateApproval(
                eq("CLM1001"), any(Approval.class)))
                .thenReturn(Optional.of(createSampleApproval()));

        mockMvc.perform(put("/api/approvals/claim/CLM1001")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                        "claimNumber": "CLM1001",
                        "policyNumber": "POL1001",
                        "decision": "APPROVED",
                        "remarks": "Updated approval"
                    }
                    """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.claimNumber").value("CLM1001"));
    }

    @Test
    void testUpdateApprovalNotFound() throws Exception {
        when(approvalService.updateApproval(
                eq("CLM9999"), any(Approval.class)))
                .thenReturn(Optional.empty());

        mockMvc.perform(put("/api/approvals/claim/CLM9999")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                        "claimNumber": "CLM9999",
                        "policyNumber": "POL1001",
                        "decision": "REJECTED",
                        "remarks": "Not found"
                    }
                    """))
                .andExpect(status().isNotFound());
    }

    @Test
    void testDeleteApproval() throws Exception {
        when(approvalService.deleteApproval("CLM1001"))
                .thenReturn(true);

        mockMvc.perform(delete("/api/approvals/claim/CLM1001"))
                .andExpect(status().isNoContent());
    }

    @Test
    void testDeleteApprovalNotFound() throws Exception {
        when(approvalService.deleteApproval("CLM9999"))
                .thenReturn(false);

        mockMvc.perform(delete("/api/approvals/claim/CLM9999"))
                .andExpect(status().isNotFound());
    }
}
