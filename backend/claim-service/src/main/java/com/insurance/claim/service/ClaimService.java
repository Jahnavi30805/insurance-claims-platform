
package com.insurance.claim.service;

import com.insurance.claim.entity.Claim;
import com.insurance.claim.repository.ClaimRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class ClaimService {

    private final ClaimRepository claimRepository;
    private final RestTemplate restTemplate;

    public ClaimService(
            ClaimRepository claimRepository,
            RestTemplate restTemplate) {
        this.claimRepository = claimRepository;
        this.restTemplate = restTemplate;
    }

    // Create Claim
    public Claim createClaim(Claim claim) {

        if (claimRepository.existsByClaimNumber(
                claim.getClaimNumber())) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Claim number already exists"
            );
        }

        return claimRepository.save(claim);
    }

    // Get All Claims
    @Transactional(readOnly = true)
    public List<Claim> getAllClaims() {
        return claimRepository.findAll();
    }

    // Get Claim by Claim Number
    @Transactional(readOnly = true)
    public Optional<Claim> getClaimByNumber(String claimNumber) {
        return claimRepository.findByClaimNumber(claimNumber);
    }

    // Get Claims by Policy Number
    @Transactional(readOnly = true)
    public List<Claim> getClaimByPolicyNumber(String policyNumber) {
        return claimRepository.findByPolicyNumber(policyNumber);
    }

    // Update Claim
    public Optional<Claim> updateClaim(
            String claimNumber,
            Claim updatedClaim) {

        return claimRepository.findByClaimNumber(claimNumber)
                .map(existingClaim -> {

                    existingClaim.setPolicyNumber(
                            updatedClaim.getPolicyNumber());

                    existingClaim.setClaimantName(
                            updatedClaim.getClaimantName());

                    existingClaim.setClaimAmount(
                            updatedClaim.getClaimAmount());

                    existingClaim.setDescription(
                            updatedClaim.getDescription());

                    existingClaim.setStatus(
                            updatedClaim.getStatus());

                    return claimRepository.save(existingClaim);
                });
    }

    // Delete Claim
    public boolean deleteClaim(String claimNumber) {

        Optional<Claim> claim =
                claimRepository.findByClaimNumber(claimNumber);

        if (claim.isPresent()) {
            claimRepository.delete(claim.get());
            return true;
        }

        return false;
    }

    // Validate Policy through Policy Service
    @Transactional(readOnly = true)
    public boolean validatePolicy(String policyNumber) {

        String url = "http://policy-service/api/policies/"
                + policyNumber + "/validate";

        try {
            Boolean result = restTemplate.getForObject(
                    url, Boolean.class);

            return Boolean.TRUE.equals(result);

        } catch (org.springframework.web.client.RestClientException ex) {

            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "Policy Service is currently unavailable"
            );
        }
    }

    // Process Claim Approval
    public String requestApproval(
            String claimNumber,
            String policyNumber) {

        if (!claimRepository.existsByClaimNumber(claimNumber)) {

            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Claim not found"
            );
        }

        if (!validatePolicy(policyNumber)) {
            return "REJECTED: Policy is invalid or inactive";
        }

        String url = "http://approval-service/api/approvals";

        ApprovalRequest request = new ApprovalRequest(
                claimNumber,
                policyNumber,
                "APPROVED",
                "Policy validation successful"
        );

        try {
            restTemplate.postForObject(
                    url, request, Object.class);

            return "APPROVED: Policy validated and approval recorded";

        } catch (org.springframework.web.client.RestClientException ex) {

            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "Approval Service is currently unavailable"
            );
        }
    }

    // Approval Request DTO
    public static class ApprovalRequest {

        private String claimNumber;
        private String policyNumber;
        private String decision;
        private String remarks;

        public ApprovalRequest() {
        }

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
