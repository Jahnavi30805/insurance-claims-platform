
package com.insurance.approval.service;

import com.insurance.approval.entity.Approval;
import com.insurance.approval.repository.ApprovalRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class ApprovalService {

    private final ApprovalRepository approvalRepository;

    public ApprovalService(ApprovalRepository approvalRepository) {
        this.approvalRepository = approvalRepository;
    }

    // Create Approval
    public Approval createApproval(Approval approval) {

        if (approvalRepository.existsByClaimNumber(
                approval.getClaimNumber())) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Approval already exists for this claim"
            );
        }

        return approvalRepository.save(approval);
    }

    // Get All Approvals
    @Transactional(readOnly = true)
    public List<Approval> getAllApprovals() {
        return approvalRepository.findAll();
    }

    // Get Approval by Claim Number
    @Transactional(readOnly = true)
    public Optional<Approval> getApprovalByClaimNumber(
            String claimNumber) {

        return approvalRepository.findByClaimNumber(claimNumber);
    }

    // Get Approvals by Policy Number
    @Transactional(readOnly = true)
    public List<Approval> getApprovalByPolicyNumber(
            String policyNumber) {

        return approvalRepository.findByPolicyNumber(policyNumber);
    }

    // Update Approval
    public Optional<Approval> updateApproval(
            String claimNumber,
            Approval updatedApproval) {

        return approvalRepository.findByClaimNumber(claimNumber)
                .map(existingApproval -> {

                    existingApproval.setPolicyNumber(
                            updatedApproval.getPolicyNumber());

                    existingApproval.setDecision(
                            updatedApproval.getDecision());

                    existingApproval.setRemarks(
                            updatedApproval.getRemarks());

                    return approvalRepository.save(existingApproval);
                });
    }

    // Delete Approval
    public boolean deleteApproval(String claimNumber) {

        Optional<Approval> approval =
                approvalRepository.findByClaimNumber(claimNumber);

        if (approval.isPresent()) {
            approvalRepository.delete(approval.get());
            return true;
        }

        return false;
    }
}
