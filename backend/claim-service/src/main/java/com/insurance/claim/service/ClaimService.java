
package com.insurance.claim.service;

import com.insurance.claim.entity.Claim;
import com.insurance.claim.repository.ClaimRepository;

import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.Optional;

@Service
public class ClaimService {

    private final ClaimRepository claimRepository;
    private final RestTemplate restTemplate;

    public ClaimService(
            ClaimRepository claimRepository,
            RestTemplate restTemplate) {
        this.claimRepository = claimRepository;
        this.restTemplate = restTemplate;
    }

    public Claim createClaim(Claim claim) {
        return claimRepository.save(claim);
    }

    public Optional<Claim> getClaimByNumber(String claimNumber) {
        return claimRepository.findByClaimNumber(claimNumber);
    }

    public Optional<Claim> getClaimByPolicyNumber(String policyNumber) {
        return claimRepository.findByPolicyNumber(policyNumber);
    }

    public boolean validatePolicy(String policyNumber) {
        String url =
                "http://policy-service/api/policies/"
                + policyNumber + "/validate";

        Boolean result = restTemplate.getForObject(
                url, Boolean.class);

        return Boolean.TRUE.equals(result);
    }

    public String requestApproval(
            String claimNumber,
            String policyNumber) {

        // Step 1: Validate the policy through Policy Service.
        if (!validatePolicy(policyNumber)) {
            return "REJECTED: Policy is invalid or inactive";
        }

        // Step 2: Ask Approval Service to save the decision.
        String url = "http://approval-service/api/approvals";

        ApprovalRequest request = new ApprovalRequest(
                claimNumber,
                policyNumber,
                "APPROVED",
                "Policy validation successful");

        restTemplate.postForObject(
                url, request, Object.class);

        return "APPROVED: Policy validated and approval recorded";
    }

    public static class ApprovalRequest {
        private String claimNumber;
        private String policyNumber;
        private String decision;
        private String remarks;

        public ApprovalRequest() {}

        public ApprovalRequest(
                String claimNumber,
                String policyNumber,
                String decision,
                String remarks) {
            this.claimNumber = claimNumber;
            this.policyNumber = policyNumber;
            this.decision = decision;
            this.remarks = remarks;
        }

        public String getClaimNumber() {
            return claimNumber;
        }

        public String getPolicyNumber() {
            return policyNumber;
        }

        public String getDecision() {
            return decision;
        }

        public String getRemarks() {
            return remarks;
        }
    }
}
