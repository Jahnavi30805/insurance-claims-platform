package com.insurance.approval.service;

import com.insurance.approval.entity.Approval;
import com.insurance.approval.repository.ApprovalRepository;

import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class ApprovalService {

    private final ApprovalRepository approvalRepository;

    public ApprovalService(ApprovalRepository approvalRepository) {
        this.approvalRepository = approvalRepository;
    }

    public Approval createApproval(Approval approval) {
        return approvalRepository.save(approval);
    }

    public Optional<Approval> getApprovalByClaimNumber(
            String claimNumber) {

        return approvalRepository.findByClaimNumber(claimNumber);
    }

    public Optional<Approval> getApprovalByPolicyNumber(
            String policyNumber) {

        return approvalRepository.findByPolicyNumber(policyNumber);
    }
}