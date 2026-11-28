
package approval_service;

import com.insurance.approval.entity.Approval;
import com.insurance.approval.repository.ApprovalRepository;
import com.insurance.approval.service.ApprovalService;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ApprovalServiceTest {

    @Mock
    private ApprovalRepository approvalRepository;

    @InjectMocks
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
    void testCreateApproval() {
        Approval approval = createSampleApproval();

        when(approvalRepository.existsByClaimNumber("CLM1001"))
                .thenReturn(false);
        when(approvalRepository.save(approval)).thenReturn(approval);

        Approval result = approvalService.createApproval(approval);

        assertNotNull(result);
        assertEquals("CLM1001", result.getClaimNumber());
        verify(approvalRepository).save(approval);
    }

    @Test
    void testDuplicateApproval() {
        Approval approval = createSampleApproval();

        when(approvalRepository.existsByClaimNumber("CLM1001"))
                .thenReturn(true);

        assertThrows(ResponseStatusException.class,
                () -> approvalService.createApproval(approval));

        verify(approvalRepository, never()).save(any());
    }

    @Test
    void testGetAllApprovals() {
        when(approvalRepository.findAll())
                .thenReturn(List.of(createSampleApproval()));

        List<Approval> result = approvalService.getAllApprovals();

        assertEquals(1, result.size());
    }

    @Test
    void testGetApprovalByClaimNumber() {
        Approval approval = createSampleApproval();

        when(approvalRepository.findByClaimNumber("CLM1001"))
                .thenReturn(Optional.of(approval));

        Optional<Approval> result =
                approvalService.getApprovalByClaimNumber("CLM1001");

        assertTrue(result.isPresent());
    }

    @Test
    void testGetApprovalByPolicyNumber() {
        when(approvalRepository.findByPolicyNumber("POL1001"))
                .thenReturn(List.of(createSampleApproval()));

        List<Approval> result =
                approvalService.getApprovalByPolicyNumber("POL1001");

        assertEquals(1, result.size());
    }

    @Test
    void testUpdateApproval() {
        Approval existing = createSampleApproval();
        Approval updated = createSampleApproval();

        updated.setDecision("REJECTED");
        updated.setRemarks("Updated decision");

        when(approvalRepository.findByClaimNumber("CLM1001"))
                .thenReturn(Optional.of(existing));
        when(approvalRepository.save(existing)).thenReturn(existing);

        Optional<Approval> result =
                approvalService.updateApproval("CLM1001", updated);

        assertTrue(result.isPresent());
        assertEquals("REJECTED", result.get().getDecision());
        assertEquals("Updated decision", result.get().getRemarks());
    }

    @Test
    void testDeleteApproval() {
        Approval approval = createSampleApproval();

        when(approvalRepository.findByClaimNumber("CLM1001"))
                .thenReturn(Optional.of(approval));

        boolean result = approvalService.deleteApproval("CLM1001");

        assertTrue(result);
        verify(approvalRepository).delete(approval);
    }
}
