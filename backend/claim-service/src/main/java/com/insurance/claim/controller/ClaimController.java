package com.insurance.claim.controller;

import com.insurance.claim.entity.Claim;
import com.insurance.claim.service.ClaimService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/claims")
public class ClaimController {

    private final ClaimService claimService;

    public ClaimController(ClaimService claimService) {
        this.claimService = claimService;
    }

    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("Claim Service is running");
    }

    @PostMapping
    public ResponseEntity<Claim> createClaim(
            @RequestBody Claim claim) {

        return ResponseEntity.ok(
                claimService.createClaim(claim)
        );
    }

    @GetMapping("/{claimNumber}")
    public ResponseEntity<Claim> getClaim(
            @PathVariable String claimNumber) {

        return claimService
                .getClaimByNumber(claimNumber)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/policy/{policyNumber}")
    public ResponseEntity<Claim> getClaimByPolicy(
            @PathVariable String policyNumber) {

        return claimService
                .getClaimByPolicyNumber(policyNumber)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    @GetMapping("/validate-policy/{policyNumber}")
    public ResponseEntity<Boolean> validatePolicy(
            @PathVariable String policyNumber) {

        return ResponseEntity.ok(
                claimService.validatePolicy(policyNumber)
        );
    }
    @PostMapping("/process-approval")
    public ResponseEntity<String> processApproval(
            @RequestParam String claimNumber,
            @RequestParam String policyNumber) {

        return ResponseEntity.ok(
                claimService.requestApproval(
                        claimNumber,
                        policyNumber
                )
        );
    }
}